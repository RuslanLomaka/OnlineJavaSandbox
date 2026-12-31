package com.example.onlinejava.security;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

/**
 * Response security headers shared by the production and dev filter chains.
 */
public final class SecurityHeaders {

  /*
   * CDN sources, each limited to one pinned library version (a CSP source
   * ending in "/" matches every file below that path). Whole CDN origins
   * would let an injected <script> load anything anyone has published to
   * jsDelivr or cdnjs, which would make script-src useless as a backstop
   * for XSS. Bumping one of these libraries in a template means bumping
   * its path here too.
   */
  private static final String DOMPURIFY = "https://cdnjs.cloudflare.com/ajax/libs/dompurify/3.5.3/";

  private static final String HIGHLIGHT_JS =
      "https://cdnjs.cloudflare.com/ajax/libs/highlight.js/11.13.0/";

  private static final String FONT_AWESOME =
      "https://cdnjs.cloudflare.com/ajax/libs/font-awesome/7.3.1/";

  private static final String EASYMDE = "https://cdn.jsdelivr.net/npm/easymde@2.21.0/";

  /**
   * Content-Security-Policy for every page.
   *
   * <ul>
   *   <li>Scripts only from this site and the exact pinned library
   *       versions used on the discussion page (DOMPurify, highlight.js,
   *       EasyMDE), never a whole CDN; the CDN scripts also carry SRI
   *       hashes. No inline scripts or eval.</li>
   *   <li>Stylesheets from this site and the pinned EasyMDE, highlight.js
   *       and Font Awesome paths. Inline styles are
   *       allowed because code sets styles at runtime: the Monaco editor,
   *       EasyMDE (via its bundled CodeMirror), the emoji picker, the
   *       problem page's pane divider and the Theory tab's animation
   *       player.</li>
   *   <li>Fonts from this site, the pinned Font Awesome path, and
   *       {@code data:} URLs (the code
   *       editor's icon font, e.g. the fold arrows, is embedded in its CSS).</li>
   *   <li>Images from this site (screenshots), GitHub avatars, and
   *       {@code data:}/{@code blob:} URLs, which vendored libraries use
   *       for images they generate (e.g. the icons inlined in Monaco's
   *       CSS).</li>
   *   <li>{@code fetch()} only to this site.</li>
   *   <li>Web workers (the code editor's) only from this site.</li>
   *   <li>No plugins, no framing, forms only post back to this site.</li>
   * </ul>
   */
  public static final String CONTENT_SECURITY_POLICY = String.join("; ",
      "default-src 'self'",
      "script-src 'self' " + DOMPURIFY + " " + HIGHLIGHT_JS + " " + EASYMDE,
      "style-src 'self' 'unsafe-inline' " + EASYMDE + " " + HIGHLIGHT_JS + " " + FONT_AWESOME,
      "font-src 'self' data: " + FONT_AWESOME,
      "img-src 'self' data: blob: https://avatars.githubusercontent.com",
      "connect-src 'self'",
      "worker-src 'self'",
      "object-src 'none'",
      "base-uri 'self'",
      "form-action 'self'",
      "frame-ancestors 'none'");

  private SecurityHeaders() {
  }

  /**
   * Applies the shared headers: CSP, a referrer policy that doesn't leak full
   * URLs to other sites, and denying framing.
   *
   * @param http the security configuration builder
   */
  public static void apply(final HttpSecurity http) {
    http.headers(headers -> headers
        .contentSecurityPolicy(csp -> csp.policyDirectives(CONTENT_SECURITY_POLICY))
        .referrerPolicy(referrer -> referrer.policy(
            ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
        .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny));
  }
}
