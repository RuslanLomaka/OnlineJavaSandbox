package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Two Sum II (Sorted Input) problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class TwoSumSortedProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] twoSumSorted(int[] numbers, int target)";

  /**
   * Returns the Two Sum II (Sorted Input) problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Two Sum II (Sorted Input)",
        Topic.TWO_POINTERS, Difficulty.MEDIUM)
        .slug("two-sum-sorted")
        .description(
            "numbers is sorted in ascending order. Return the indexes [i, j], with i < j, "
                + "of the two values that add up to target. Exactly one such pair exists. Use "
                + "O(1) extra space.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return 0-based indexes [i, j] with i < j.",
                "Do not use the same element twice.",
                "Use O(1) extra space: no hash map.",
                "Exactly one answer exists."
            ))
        .examples(
            List.of(
                "Input: [2, 7, 11, 15], target = 9 → Output: [0, 1]",
                "Input: [2, 3, 4], target = 6 → Output: [0, 2]"
            ))
        .hint(
            "Start one pointer at each end. If the sum is too small, move the left pointer "
                + "right; if it is too large, move the right pointer left.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Two Sum II (Sorted Input).
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "new int[]{0, 1}",
            "twoSumSorted(new int[]{2, 7, 11, 15}, 9)")
        .test(
            "skips the middle",
            "new int[]{0, 2}",
            "twoSumSorted(new int[]{2, 3, 4}, 6)")
        .test(
            "negative target",
            "new int[]{0, 1}",
            "twoSumSorted(new int[]{-1, 0}, -1)")
        .test(
            "equal values",
            "new int[]{1, 2}",
            "twoSumSorted(new int[]{1, 3, 3, 8}, 6)")
        .test(
            "first and last",
            "new int[]{0, 4}",
            "twoSumSorted(new int[]{1, 2, 3, 4, 9}, 10)")
        .test(
            "negative values",
            "new int[]{1, 3}",
            "twoSumSorted(new int[]{-8, -3, 0, 5, 9}, 2)")
        .build(solutionCode);
  }
}
