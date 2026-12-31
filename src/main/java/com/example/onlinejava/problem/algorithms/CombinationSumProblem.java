package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Combination Sum problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class CombinationSumProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static List<List<Integer>> combinationSum(int[] candidates, int target)";

  /**
   * Returns the Combination Sum problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Combination Sum",
        Topic.RECURSION, Difficulty.MEDIUM)
        .slug("combination-sum")
        .description(
            "candidates are distinct positive integers. Return every unique combination of "
                + "candidates that adds up to target, where each candidate can be used any number "
                + "of times. The combinations, and the values inside each one, can be in any "
                + "order, but no combination may appear twice.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "A candidate can be used more than once.",
                "Two combinations with the same values in a different order count as the "
                    + "same one.",
                "Return an empty list if nothing adds up to target."
            ))
        .examples(
            List.of(
                "Input: candidates = [2, 3, 6, 7], target = 7 → Output: [[2, 2, 3], [7]]",
                "Input: candidates = [2, 3, 5], target = 8 → Output: [[2, 2, 2, 2], [2, 3, "
                    + "3], [3, 5]]"
            ))
        .hint(
            "Backtrack, but only ever pick a candidate at the same index or later than the "
                + "last one you picked. That way each combination is built in exactly one order.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Combination Sum.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .testAnyOrderDeep(
            "basic case",
            "List.of(List.of(2, 2, 3), List.of(7))",
            "combinationSum(new int[]{2, 3, 6, 7}, 7)")
        .testAnyOrderDeep(
            "several combinations",
            "List.of(List.of(2, 2, 2, 2), List.of(2, 3, 3), List.of(3, 5))",
            "combinationSum(new int[]{2, 3, 5}, 8)")
        .testAnyOrderDeep(
            "unsorted candidates",
            "List.of(List.of(7), List.of(2, 2, 3))",
            "combinationSum(new int[]{7, 3, 2}, 7)")
        .testAnyOrderDeep(
            "repeat one candidate",
            "List.of(List.of(1, 1))",
            "combinationSum(new int[]{1}, 2)")
        .testAnyOrderDeep(
            "impossible",
            "List.of()",
            "combinationSum(new int[]{2}, 1)")
        .testAnyOrderDeep(
            "impossible with several candidates",
            "List.of()",
            "combinationSum(new int[]{5, 10}, 3)")
        .build(solutionCode);
  }
}
