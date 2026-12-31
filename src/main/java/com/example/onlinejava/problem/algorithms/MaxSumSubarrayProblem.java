package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Maximum Sum Subarray of Size K problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MaxSumSubarrayProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int maxSumSubarray(int[] nums, int k)";

  /**
   * Returns the Maximum Sum Subarray of Size K problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Maximum Sum Subarray of Size K",
        Topic.SLIDING_WINDOW, Difficulty.EASY)
        .slug("max-sum-subarray")
        .description(
            "Return the largest sum of any k consecutive values in nums. 1 ≤ k ≤ "
                + "nums.length.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "The window is exactly k consecutive values.",
                "Values can be negative, so the answer can be negative too.",
                "Aim for O(n) time, not O(n × k)."
            ))
        .examples(
            List.of(
                "Input: [2, 1, 5, 1, 3, 2], k = 3 → Output: 9 (5 + 1 + 3)",
                "Input: [2, 3, 4, 1, 5], k = 2 → Output: 7 (3 + 4)"
            ))
        .hint(
            "Sum the first k values. Then slide the window one step at a time: add the "
                + "value that enters on the right and subtract the one that leaves on the left.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Maximum Sum Subarray of Size K.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "9",
            "maxSumSubarray(new int[]{2, 1, 5, 1, 3, 2}, 3)")
        .test(
            "window of two",
            "7",
            "maxSumSubarray(new int[]{2, 3, 4, 1, 5}, 2)")
        .test(
            "all negative",
            "-7",
            "maxSumSubarray(new int[]{-5, -2, -8, -1}, 2)")
        .test(
            "best window at the start",
            "17",
            "maxSumSubarray(new int[]{9, 8, 1, 1}, 2)")
        .test(
            "best window at the end",
            "11",
            "maxSumSubarray(new int[]{1, 1, 1, 10}, 2)")
        .test(
            "window of one",
            "9",
            "maxSumSubarray(new int[]{4, -1, 9}, 1)")
        .test(
            "window is the whole array",
            "6",
            "maxSumSubarray(new int[]{1, 2, 3}, 3)")
        .build(solutionCode);
  }
}
