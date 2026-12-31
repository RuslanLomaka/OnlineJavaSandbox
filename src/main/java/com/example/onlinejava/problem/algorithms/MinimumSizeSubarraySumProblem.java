package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Minimum Size Subarray Sum problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MinimumSizeSubarraySumProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int minSubArrayLen(int target, int[] nums)";

  /**
   * Returns the Minimum Size Subarray Sum problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Minimum Size Subarray Sum",
        Topic.SLIDING_WINDOW, Difficulty.MEDIUM)
        .slug("minimum-size-subarray-sum")
        .description(
            "nums contains positive integers. Return the length of the shortest run of "
                + "consecutive values whose sum is at least target, or 0 if there is no such run.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "The run's sum must be at least target (not exactly).",
                "Return 0 if no run reaches target.",
                "All values are positive.",
                "Aim for O(n) time."
            ))
        .examples(
            List.of(
                "Input: target = 7, nums = [2, 3, 1, 2, 4, 3] → Output: 2 ([4, 3])",
                "Input: target = 4, nums = [1, 4, 4] → Output: 1"
            ))
        .hint(
            "Grow the window to the right until its sum reaches target, then shrink it from "
                + "the left for as long as it still does, recording the length each time.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Minimum Size Subarray Sum.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "2",
            "minSubArrayLen(7, new int[]{2, 3, 1, 2, 4, 3})")
        .test(
            "single value is enough",
            "1",
            "minSubArrayLen(4, new int[]{1, 4, 4})")
        .test(
            "needs a middle window",
            "3",
            "minSubArrayLen(11, new int[]{1, 2, 3, 4, 5})")
        .test(
            "needs everything",
            "5",
            "minSubArrayLen(15, new int[]{1, 2, 3, 4, 5})")
        .test(
            "never enough",
            "0",
            "minSubArrayLen(11, new int[]{1, 1, 1, 1, 1, 1, 1, 1})")
        .test(
            "single value",
            "1",
            "minSubArrayLen(1, new int[]{5})")
        .test(
            "empty array",
            "0",
            "minSubArrayLen(3, new int[]{})")
        .build(solutionCode);
  }
}
