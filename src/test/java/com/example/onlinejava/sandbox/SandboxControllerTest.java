package com.example.onlinejava.sandbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.onlinejava.problem.ProblemRegistry;
import com.example.onlinejava.ratelimit.UserRateLimiter;
import com.example.onlinejava.security.DevSecurityConfig;
import com.example.onlinejava.user.AppUser;
import com.example.onlinejava.user.AppUserPrincipal;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/**
 * Web-layer tests for {@link SandboxController}; the RabbitMQ gateway is mocked.
 * Each test signs in a different user, so their run budgets don't interact.
 */
@WebMvcTest(SandboxController.class)
@Import({ProblemRegistry.class, DevSecurityConfig.class, UserRateLimiter.class})
@ActiveProfiles("dev")
class SandboxControllerTest {

  @Autowired
  private MockMvc mockMvc;

  @MockitoBean
  private SandboxExecutionGateway gateway;

  @Test
  void runForwardsSourceToGateway() throws Exception {
    when(gateway.execute("class Main {}")).thenReturn("ok");

    mockMvc.perform(post("/sandbox/run")
            .with(user(1))
            .contentType(MediaType.TEXT_PLAIN)
            .content("class Main {}"))
        .andExpect(status().isOk())
        .andExpect(content().string("ok"));
  }

  @Test
  void runProblemWrapsSolutionInTestHarness() throws Exception {
    when(gateway.execute(anyString())).thenReturn("All tests passed");

    mockMvc.perform(post("/problems/bubble-sort/run")
            .with(user(2))
            .contentType(MediaType.TEXT_PLAIN)
            .content("// my solution"))
        .andExpect(status().isOk())
        .andExpect(content().string("All tests passed"));

    verify(gateway).execute(argThat(source ->
        source.contains("// my solution") && source.contains("public class Main")));
  }

  @Test
  void runProblemReturns404ForUnknownSlug() throws Exception {
    mockMvc.perform(post("/problems/nope/run")
            .with(user(3))
            .contentType(MediaType.TEXT_PLAIN)
            .content("x"))
        .andExpect(status().isNotFound());

    verify(gateway, never()).execute(anyString());
  }

  @Test
  void runIsRateLimitedPerUser() throws Exception {
    when(gateway.execute(anyString())).thenReturn("ok");
    final int budget = UserRateLimiter.Action.RUN.capacity();

    for (int i = 0; i < budget; i++) {
      mockMvc.perform(post("/sandbox/run").with(user(4))
              .contentType(MediaType.TEXT_PLAIN).content("class Main {}"))
          .andExpect(status().isOk());
    }
    mockMvc.perform(post("/problems/bubble-sort/run").with(user(4))
            .contentType(MediaType.TEXT_PLAIN).content("// x"))
        .andExpect(status().isTooManyRequests());

    // Another user still has their full budget.
    mockMvc.perform(post("/sandbox/run").with(user(5))
            .contentType(MediaType.TEXT_PLAIN).content("class Main {}"))
        .andExpect(status().isOk());
  }

  @Test
  void secondRunWhileFirstIsInFlightIsRefused() throws Exception {
    final CountDownLatch started = new CountDownLatch(1);
    final CountDownLatch release = new CountDownLatch(1);
    // Only the first call blocks; later calls (user 8, user 7's retry) return at once.
    when(gateway.execute(anyString())).thenAnswer(invocation -> {
      if (started.getCount() > 0) {
        started.countDown();
        release.await(10, TimeUnit.SECONDS);
      }
      return "ok";
    });

    final ExecutorService executor = Executors.newSingleThreadExecutor();
    try {
      final Future<MvcResult> first = executor.submit(() -> mockMvc.perform(
              post("/sandbox/run").with(user(7))
                  .contentType(MediaType.TEXT_PLAIN).content("class Main {}"))
          .andReturn());
      assertThat(started.await(10, TimeUnit.SECONDS)).isTrue();

      mockMvc.perform(post("/problems/bubble-sort/run").with(user(7))
              .contentType(MediaType.TEXT_PLAIN).content("// x"))
          .andExpect(status().isTooManyRequests());
      // Other users aren't blocked by user 7's run.
      mockMvc.perform(post("/sandbox/run").with(user(8))
              .contentType(MediaType.TEXT_PLAIN).content("class Main {}"))
          .andExpect(status().isOk());

      release.countDown();
      final int firstStatus = first.get(10, TimeUnit.SECONDS).getResponse().getStatus();
      assertThat(firstStatus).isEqualTo(200);
    } finally {
      release.countDown();
      executor.shutdownNow();
    }

    // Once the first run finished, user 7 can run again.
    mockMvc.perform(post("/sandbox/run").with(user(7))
            .contentType(MediaType.TEXT_PLAIN).content("class Main {}"))
        .andExpect(status().isOk());
  }

  @Test
  void oversizedSourceIsRejectedWithoutRunning() throws Exception {
    final String tooLong = "x".repeat(SandboxController.MAX_SOURCE_LENGTH + 1);

    mockMvc.perform(post("/sandbox/run").with(user(6))
            .contentType(MediaType.TEXT_PLAIN).content(tooLong))
        .andExpect(status().isPayloadTooLarge());

    verify(gateway, never()).execute(anyString());
  }

  @Test
  void runWithoutSignedInUserIsUnauthorized() throws Exception {
    mockMvc.perform(post("/sandbox/run")
            .contentType(MediaType.TEXT_PLAIN).content("class Main {}"))
        .andExpect(status().isUnauthorized());

    verify(gateway, never()).execute(anyString());
  }

  private static RequestPostProcessor user(final long id) {
    final AppUser appUser =
        new AppUser("github", String.valueOf(id), "user" + id, "User " + id, null, Instant.now());
    ReflectionTestUtils.setField(appUser, "id", id);
    final AppUserPrincipal principal = new AppUserPrincipal(appUser, Map.of("login", "user" + id),
        AuthorityUtils.createAuthorityList("OAUTH2_USER"));
    return authentication(
        new OAuth2AuthenticationToken(principal, principal.getAuthorities(), "github"));
  }
}
