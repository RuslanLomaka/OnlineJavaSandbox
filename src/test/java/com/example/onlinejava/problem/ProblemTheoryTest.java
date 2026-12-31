package com.example.onlinejava.problem;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Every problem needs a Theory tab: {@code templates/theory/{slug}.html} with
 * a {@code theory} fragment (problem.html includes it by slug and would fail
 * to render without it) and at least one step-through animation for the
 * problem's own tracer ({@code data-viz="{slug}"}, see
 * {@code static/js/theory/tracers.js}).
 */
class ProblemTheoryTest {

  static Stream<String> slugs() {
    return new ProblemRegistry().problemsInOrder().stream().map(Problem::getSlug);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("slugs")
  void everyProblemHasTheoryFragmentWithAnimation(final String slug) throws IOException {
    final String path = "/templates/theory/" + slug + ".html";
    try (InputStream in = getClass().getResourceAsStream(path)) {
      assertThat(in).as("missing %s", path).isNotNull();
      final String html = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      assertThat(html)
          .contains("th:fragment=\"theory\"")
          .contains("data-viz=\"" + slug + "\"")
          .contains("<math");
    }
  }
}
