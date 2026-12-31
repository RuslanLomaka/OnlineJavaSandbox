package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the 3Sum problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ThreeSumProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static List<List<Integer>> threeSum(int[] nums)";

  /**
   * Returns the 3Sum problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "3Sum",
        Topic.TWO_POINTERS, Difficulty.MEDIUM)
        .slug("three-sum")
        .description(
            "Return every unique triplet of values from three different positions in nums "
                + "whose sum is 0. The triplets, and the values inside each one, can be in any "
                + "order, but no triplet may appear twice.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Each triplet uses three different positions.",
                "The three values add up to 0.",
                "No triplet appears twice, even if values repeat in nums.",
                "Aim for O(n²) time."
            ))
        .examples(
            List.of(
                "Input: [-1, 0, 1, 2, -1, -4] → Output: [[-1, -1, 2], [-1, 0, 1]]",
                "Input: [0, 1, 1] → Output: []",
                "Input: [0, 0, 0] → Output: [[0, 0, 0]]"
            ))
        .hint(
            "Sort nums. For each i, look for two values after it that sum to −nums[i] with "
                + "two pointers. Skip values equal to the one you just used, at i and at both "
                + "pointers.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * 3Sum.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .testAnyOrderDeep(
            "basic case",
            "List.of(List.of(-1, -1, 2), List.of(-1, 0, 1))",
            "threeSum(new int[]{-1, 0, 1, 2, -1, -4})")
        .testAnyOrderDeep(
            "two triplets",
            "List.of(List.of(-2, 0, 2), List.of(-2, 1, 1))",
            "threeSum(new int[]{-2, 0, 1, 1, 2})")
        .testAnyOrderDeep(
            "unsorted input",
            "List.of(List.of(-3, 1, 2))",
            "threeSum(new int[]{1, 2, -3})")
        .testAnyOrderDeep(
            "three zeros",
            "List.of(List.of(0, 0, 0))",
            "threeSum(new int[]{0, 0, 0})")
        .testAnyOrderDeep(
            "no duplicate triplets",
            "List.of(List.of(0, 0, 0))",
            "threeSum(new int[]{0, 0, 0, 0})")
        .testAnyOrderDeep(
            "no triplet",
            "List.of()",
            "threeSum(new int[]{3, -2, 1, 0})")
        .testAnyOrderDeep(
            "too few values",
            "List.of()",
            "threeSum(new int[]{0, 1})")
        .testAnyOrderDeep(
            "empty array",
            "List.of()",
            "threeSum(new int[]{})")
        .build(solutionCode);
  }
}
