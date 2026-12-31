package com.example.onlinejava.problem;

/**
 * A coding problem's metadata and the test harness used to grade a
 * submitted solution. Implemented once per problem and registered in
 * {@link ProblemRegistry}.
 *
 * <p>A new problem also needs, or the build fails: reference solutions in
 * {@code src/test/resources/solutions/{slug}.txt} and
 * {@code {slug}.wrong.txt} ({@code HarnessVerificationTest}), and a Theory
 * tab: {@code templates/theory/{slug}.html} plus a tracer for its
 * animation in {@code static/js/theory/tracers.js}
 * ({@code ProblemTheoryTest}, {@code theory-tracers.test.mjs}).
 */
public interface ProblemDefinition {

  /**
   * Returns the problem's metadata and content.
   *
   * @return the problem definition
   */
  Problem getProblem();

  /**
   * Builds the complete Java source used to test a submitted solution.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  String buildTestSource(String solutionCode);
}