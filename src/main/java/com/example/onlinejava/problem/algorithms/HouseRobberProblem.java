package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the House Robber problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class HouseRobberProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int rob(int[] houses)";

  /**
   * Returns the House Robber problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "House Robber",
        Topic.DYNAMIC_PROGRAMMING, Difficulty.MEDIUM)
        .slug("house-robber")
        .description(
            "Each value is the amount of money in a house along a street. You cannot rob "
                + "two neighbouring houses. Return the largest total you can rob.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Never rob two houses that are next to each other.",
                "Skipping several houses in a row is allowed.",
                "Return 0 for an empty street.",
                "Aim for O(n) time and O(1) extra space."
            ))
        .examples(
            List.of(
                "Input: [1, 2, 3, 1] → Output: 4 (1 + 3)",
                "Input: [2, 7, 9, 3, 1] → Output: 12 (2 + 9 + 1)"
            ))
        .hint(
            "For each house, the best total so far is the larger of skipping it (the best "
                + "up to the previous house) and robbing it (its money plus the best up to two "
                + "houses back).")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * House Robber.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "4",
            "rob(new int[]{1, 2, 3, 1})")
        .test(
            "longer street",
            "12",
            "rob(new int[]{2, 7, 9, 3, 1})")
        .test(
            "skip two in a row",
            "4",
            "rob(new int[]{2, 1, 1, 2})")
        .test(
            "both ends",
            "20",
            "rob(new int[]{10, 1, 1, 10})")
        .test(
            "two houses",
            "2",
            "rob(new int[]{2, 1})")
        .test(
            "all empty",
            "0",
            "rob(new int[]{0, 0, 0})")
        .test(
            "single house",
            "5",
            "rob(new int[]{5})")
        .test(
            "no houses",
            "0",
            "rob(new int[]{})")
        .build(solutionCode);
  }
}
