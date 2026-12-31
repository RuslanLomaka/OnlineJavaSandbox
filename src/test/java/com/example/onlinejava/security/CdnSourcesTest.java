package com.example.onlinejava.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Checks that every CDN file a template loads is allowed by
 * {@link SecurityHeaders#CONTENT_SECURITY_POLICY}. The CSP allows only
 * pinned library paths, so a version bump in a template (by hand or by
 * Renovate) without the matching CSP change would silently block the file
 * in the browser; this test fails instead.
 */
class CdnSourcesTest {

  private static final Pattern CDN_URL =
      Pattern.compile("https://(?:cdnjs\\.cloudflare\\.com|cdn\\.jsdelivr\\.net)/[^\"'\\s)]+");

  @Test
  void everyTemplateCdnUrlIsCoveredByTheCsp() throws IOException {
    final List<String> sources = new ArrayList<>();
    for (final String directive : SecurityHeaders.CONTENT_SECURITY_POLICY.split(";\\s*")) {
      for (final String source : directive.split(" ")) {
        if (source.startsWith("https://")) {
          sources.add(source);
        }
      }
    }

    final List<String> urls = new ArrayList<>();
    try (Stream<Path> files = Files.walk(Path.of("src/main/resources/templates"))) {
      for (final Path file : files.filter(p -> p.toString().endsWith(".html")).toList()) {
        final Matcher matcher = CDN_URL.matcher(Files.readString(file));
        while (matcher.find()) {
          urls.add(matcher.group());
        }
      }
    }

    assertThat(urls).as("templates load CDN files").isNotEmpty();
    for (final String url : urls) {
      assertThat(sources)
          .as("CSP source covering %s", url)
          .anyMatch(source -> source.endsWith("/") && url.startsWith(source));
    }
  }
}
