package com.example.onlinejava.security;

import com.example.onlinejava.user.AppUserLoginService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;

/**
 * Security configuration active when the {@code dev} profile is not set,
 * requiring OAuth2 authentication for all routes except a small public set.
 */
@Configuration
@Profile("!dev")
public class SecurityConfig {

  /** Where unauthenticated page requests are sent to start the GitHub login. */
  private static final String GITHUB_LOGIN_URL = "/oauth2/authorization/github";

  /**
   * Builds the production security filter chain: permits login-related
   * routes, requires OAuth2 authentication for everything else, and keeps
   * CSRF protection on for every state-changing request.
   *
   * <p>Every successful login goes through {@link AppUserLoginService},
   * which records the user in the database and makes the principal an
   * {@link com.example.onlinejava.user.AppUserPrincipal}.
   *
   * @param http the security configuration builder
   * @param appUserLoginService records logins and builds the principal
   * @return the configured filter chain
   */
  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      AppUserLoginService appUserLoginService
  ) {

    http
        .authorizeHttpRequests(authorize -> authorize
            .requestMatchers("/", "/index.html", "/css/login.css", "/manifest.json",
                "/icons/**", "/oauth2/**", "/login/**",
                "/datenschutz.html", "/css/legal.css")
            .permitAll()

            .anyRequest()
            .authenticated())

        .oauth2Login(oauth -> oauth
            .userInfoEndpoint(userInfo -> userInfo.userService(appUserLoginService))
            .defaultSuccessUrl("/sandbox", true))

        // JSON API calls and the run endpoints (all called with fetch) get a
        // plain 401 instead of a redirect to GitHub: fetch cannot follow a
        // cross-origin redirect and would only report "Failed to fetch", so
        // the page's JavaScript shows a "please sign in" message instead.
        // Pages keep redirecting to the GitHub login. Registering any entry
        // point here replaces oauth2Login's default, so both must be listed.
        .exceptionHandling(exceptions -> exceptions
            .defaultAuthenticationEntryPointFor(
                new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                new OrRequestMatcher(
                    PathPatternRequestMatcher.pathPattern("/api/**"),
                    PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/sandbox/run"),
                    PathPatternRequestMatcher.pathPattern(HttpMethod.POST, "/problems/*/run")))
            .defaultAuthenticationEntryPointFor(
                new LoginUrlAuthenticationEntryPoint(GITHUB_LOGIN_URL),
                AnyRequestMatcher.INSTANCE));

    // CSRF protection stays on for every state-changing request, the two run
    // endpoints included: their fetch() calls send csrfHeaders() (csrf.js),
    // with the token from the fragments/csrf meta tags. A text/plain POST is
    // a "simple" request any other site can send without a CORS preflight,
    // so without the token a malicious page could run code as its visitor.

    SecurityHeaders.apply(http);

    return http.build();
  }
}
