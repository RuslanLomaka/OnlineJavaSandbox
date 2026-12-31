package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Remove Duplicates from Sorted Array problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class RemoveDuplicatesSortedProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int removeDuplicates(int[] nums)";

  /**
   * Returns the Remove Duplicates from Sorted Array problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Remove Duplicates from Sorted Array",
        Topic.TWO_POINTERS, Difficulty.EASY)
        .slug("remove-duplicates-sorted")
        .description(
            "nums is sorted in ascending order. Remove the duplicates in place so that each "
                + "value appears once in the first k positions, in the same order, and return k. "
                + "What is left after the first k positions doesn't matter.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return k, the number of distinct values.",
                "nums[0..k) holds the distinct values in ascending order.",
                "Work in place: no second array.",
                "Handle an empty array."
            ))
        .examples(
            List.of(
                "Input: [1, 1, 2] → Output: 2, with nums starting [1, 2]",
                "Input: [0, 0, 1, 1, 1, 2, 2, 3, 3, 4] → Output: 5, with nums starting [0, "
                    + "1, 2, 3, 4]"
            ))
        .hint(
            "Keep a write index k. Walk through nums, and whenever a value differs from "
                + "nums[k − 1], write it at nums[k] and increase k.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Remove Duplicates from Sorted Array.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers("""
            // Runs the user's method and shows k and the first k values.
            private static String dedupe(int... nums) {
                int k = removeDuplicates(nums);
                int shown = Math.max(0, Math.min(k, nums.length));
                return "k = " + k + ", " + Arrays.toString(Arrays.copyOf(nums, shown));
            }
            """)
        .test(
            "basic case",
            "\"k = 2, [1, 2]\"",
            "dedupe(1, 1, 2)")
        .test(
            "longer array",
            "\"k = 5, [0, 1, 2, 3, 4]\"",
            "dedupe(0, 0, 1, 1, 1, 2, 2, 3, 3, 4)")
        .test(
            "negative values",
            "\"k = 3, [-2, -1, 0]\"",
            "dedupe(-2, -2, -1, 0, 0)")
        .test(
            "no duplicates",
            "\"k = 3, [1, 2, 3]\"",
            "dedupe(1, 2, 3)")
        .test(
            "all the same",
            "\"k = 1, [3]\"",
            "dedupe(3, 3, 3)")
        .test(
            "single value",
            "\"k = 1, [7]\"",
            "dedupe(7)")
        .test(
            "empty array",
            "\"k = 0, []\"",
            "dedupe()")
        .build(solutionCode);
  }
}
