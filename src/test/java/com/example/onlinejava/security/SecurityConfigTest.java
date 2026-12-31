package com.example.onlinejava.security;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.onlinejava.PageController;
import com.example.onlinejava.problem.ProblemRegistry;
import com.example.onlinejava.ratelimit.UserRateLimiter;
import com.example.onlinejava.sandbox.SandboxController;
import com.example.onlinejava.sandbox.SandboxExecutionGateway;
import com.example.onlinejava.user.AppUser;
import com.example.onlinejava.user.AppUserLoginService;
import com.example.onlinejava.user.AppUserPrincipal;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Verifies the production {@link SecurityConfig} rules: which routes are
 * public, that everything else requires an OAuth2 login, and CSRF handling.
 */
@WebMvcTest({PageController.class, SandboxController.class})
@Import({ProblemRegistry.class, SecurityConfig.class, UserRateLimiter.class})
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.security.oauth2.client.registration.github.client-id=test-id",
    "spring.security.oauth2.client.registration.github.client-secret=test-secret"
})
class SecurityConfigTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private SandboxExecutionGateway gateway;

  @MockitoBean
  private AppUserLoginService appUserLoginService;

  /** One Impressum on the owner's course site covers all of their sites. */
  private static final String IMPRESSUM_LINK =
      "href=\"https://edv.ruslanlomaka.org/impressum/\"";

  private static final String DATENSCHUTZ_LINK = "href=\"/datenschutz.html\"";

  @Test
  void anonymousUserCanReadPrivacyPolicy() throws Exception {
    mockMvc.perform(get("/datenschutz.html"))
        .andExpect(status().isOk())
        .andExpect(content().string(allOf(
            containsString("1. Verantwortlicher"),
            containsString(IMPRESSUM_LINK))));
    mockMvc.perform(get("/css/legal.css"))
        .andExpect(status().isOk());
  }

  @Test
  void loginPageLinksToImpressumAndPrivacyPolicy() throws Exception {
    mockMvc.perform(get("/index.html"))
        .andExpect(status().isOk())
        .andExpect(content().string(allOf(
            containsString(IMPRESSUM_LINK),
            containsString(DATENSCHUTZ_LINK))));
  }

  @Test
  void signedInPagesLinkToImpressumAndPrivacyPolicy() throws Exception {
    mockMvc.perform(get("/sandbox").with(oauth2Login()))
        .andExpect(status().isOk())
        .andExpect(content().string(allOf(
            containsString(IMPRESSUM_LINK),
            containsString(DATENSCHUTZ_LINK))));
  }

  @Test
  void anonymousUserIsRedirectedToLogin() throws Exception {
    mockMvc.perform(get("/sandbox"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("/oauth2/authorization/github"));
  }

  @Test
  void anonymousSandboxRunGetsUnauthorizedInsteadOfRedirect() throws Exception {
    // With a CSRF token, so the request gets past the CSRF filter to the
    // login check (without one it is a 403, which the page treats the same).
    mockMvc.perform(post("/sandbox/run")
            .with(csrf())
            .contentType(MediaType.TEXT_PLAIN)
            .content("public class Main {}"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void anonymousProblemRunGetsUnauthorizedInsteadOfRedirect() throws Exception {
    mockMvc.perform(post("/problems/bubble-sort/run")
            .with(csrf())
            .contentType(MediaType.TEXT_PLAIN)
            .content("return;"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void anonymousUserCannotReachProblemPages() throws Exception {
    mockMvc.perform(get("/problems/arrays/bubble-sort"))
        .andExpect(status().is3xxRedirection());
  }

  @Test
  void loggedInUserCanReachSandbox() throws Exception {
    mockMvc.perform(get("/sandbox").with(oauth2Login()))
        .andExpect(status().isOk());
  }

  @Test
  void sandboxRunRequiresCsrfToken() throws Exception {
    mockMvc.perform(post("/sandbox/run")
            .with(appUser())
            .contentType(MediaType.TEXT_PLAIN)
            .content("x"))
        .andExpect(status().isForbidden());
  }

  @Test
  void sandboxRunSucceedsWithCsrfToken() throws Exception {
    mockMvc.perform(post("/sandbox/run")
            .with(appUser())
            .with(csrf())
            .contentType(MediaType.TEXT_PLAIN)
            .content("x"))
        .andExpect(status().isOk());
  }

  @Test
  void sandboxPageRendersCsrfMetaTags() throws Exception {
    mockMvc.perform(get("/sandbox").with(oauth2Login()))
        .andExpect(status().isOk())
        .andExpect(content().string(allOf(
            containsString("<meta name=\"_csrf\""),
            containsString("/js/csrf.js"))));
  }

  @Test
  void problemRunRequiresCsrfToken() throws Exception {
    mockMvc.perform(post("/problems/bubble-sort/run")
            .with(oauth2Login())
            .contentType(MediaType.TEXT_PLAIN)
            .content("x"))
        .andExpect(status().isForbidden());
  }

  @Test
  void problemRunSucceedsWithCsrfToken() throws Exception {
    mockMvc.perform(post("/problems/bubble-sort/run")
            .with(appUser())
            .with(csrf())
            .contentType(MediaType.TEXT_PLAIN)
            .content("x"))
        .andExpect(status().isOk());
  }

  @Test
  void pagesSendContentSecurityPolicy() throws Exception {
    mockMvc.perform(get("/sandbox").with(oauth2Login()))
        .andExpect(header().string("Content-Security-Policy",
            allOf(
                containsString("script-src 'self' https://cdnjs.cloudflare.com/ajax/libs/dompurify/"),
                // Never a whole CDN origin: anyone can publish scripts there.
                not(containsString("https://cdn.jsdelivr.net ")),
                not(containsString("https://cdnjs.cloudflare.com ")),
                not(containsString("https://cdnjs.cloudflare.com;")),
                containsString("object-src 'none'"),
                containsString("frame-ancestors 'none'"),
                containsString("connect-src 'self'"),
                containsString("worker-src 'self'"),
                // Monaco's icon font (fold arrows etc.) is embedded as a data: URL.
                containsString("font-src 'self' data:"))))
        .andExpect(header().string("X-Frame-Options", "DENY"))
        .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));
  }

  /**
   * Signs in with the principal production logins produce (an
   * {@link AppUserPrincipal}); the run endpoints need its user id for the
   * per-user rate limit.
   */
  private static RequestPostProcessor appUser() {
    final AppUser user = new AppUser("github", "1", "alice", "Alice", null, Instant.now());
    ReflectionTestUtils.setField(user, "id", 1L);
    return oauth2Login().oauth2User(new AppUserPrincipal(user, Map.of("login", "alice"),
        AuthorityUtils.createAuthorityList("OAUTH2_USER")));
  }
}
