package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Integer Square Root problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class IntegerSquareRootProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int mySqrt(int x)";

  /**
   * Returns the Integer Square Root problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Integer Square Root",
        Topic.SEARCHING, Difficulty.EASY)
        .slug("integer-square-root")
        .description(
            "Return the square root of the non-negative integer x, rounded down to an "
                + "integer, without using Math.sqrt or Math.pow.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return the largest r with r × r ≤ x.",
                "Do not use Math.sqrt or Math.pow.",
                "x can be as large as Integer.MAX_VALUE; watch out for overflow.",
                "Aim for O(log x) time."
            ))
        .examples(
            List.of(
                "Input: 4 → Output: 2",
                "Input: 8 → Output: 2 (the real root is 2.83...)"
            ))
        .hint(
            "Binary search for r between 0 and x. Compute mid × mid as a long, or compare "
                + "mid with x / mid, so the square doesn't overflow.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Integer Square Root.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "perfect square",
            "2",
            "mySqrt(4)")
        .test(
            "rounds down",
            "2",
            "mySqrt(8)")
        .test(
            "just below a square",
            "3",
            "mySqrt(15)")
        .test(
            "larger square",
            "4",
            "mySqrt(16)")
        .test(
            "zero",
            "0",
            "mySqrt(0)")
        .test(
            "one",
            "1",
            "mySqrt(1)")
        .test(
            "large value",
            "46339",
            "mySqrt(2147395599)")
        .test(
            "largest int",
            "46340",
            "mySqrt(Integer.MAX_VALUE)")
        .build(solutionCode);
  }
}
