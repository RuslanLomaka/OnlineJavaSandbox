package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Rotate Array problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class RotateArrayProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static void rotate(int[] nums, int k)";

  /**
   * Returns the Rotate Array problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Rotate Array",
        Topic.ARRAYS, Difficulty.MEDIUM)
        .slug("rotate-array")
        .description(
            "Rotate the array to the right by k steps in place: every value moves k places "
                + "to the right, and values that fall off the end wrap around to the front. k can "
                + "be larger than the array's length.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Change nums in place; the method returns nothing.",
                "k is 0 or more and can be larger than nums.length.",
                "Handle an empty array.",
                "Aim for O(1) extra space."
            ))
        .examples(
            List.of(
                "Input: [1, 2, 3, 4, 5, 6, 7], k = 3 → Output: [5, 6, 7, 1, 2, 3, 4]",
                "Input: [-1, -100, 3, 99], k = 2 → Output: [3, 99, -1, -100]"
            ))
        .hint(
            "Reduce k modulo the length. Then reverse the whole array, reverse the first k "
                + "values, and reverse the rest.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Rotate Array.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers("""
            // Runs the user's method and returns the array it changed.
            private static int[] afterRotate(int[] nums, int k) {
                rotate(nums, k);
                return nums;
            }
            """)
        .test(
            "basic case",
            "new int[]{5, 6, 7, 1, 2, 3, 4}",
            "afterRotate(new int[]{1, 2, 3, 4, 5, 6, 7}, 3)")
        .test(
            "negative values",
            "new int[]{3, 99, -1, -100}",
            "afterRotate(new int[]{-1, -100, 3, 99}, 2)")
        .test(
            "k is zero",
            "new int[]{1, 2, 3}",
            "afterRotate(new int[]{1, 2, 3}, 0)")
        .test(
            "k equals the length",
            "new int[]{1, 2, 3}",
            "afterRotate(new int[]{1, 2, 3}, 3)")
        .test(
            "k larger than the length",
            "new int[]{3, 1, 2}",
            "afterRotate(new int[]{1, 2, 3}, 4)")
        .test(
            "rotate by one",
            "new int[]{4, 1, 2, 3}",
            "afterRotate(new int[]{1, 2, 3, 4}, 1)")
        .test(
            "single value",
            "new int[]{7}",
            "afterRotate(new int[]{7}, 5)")
        .test(
            "empty array",
            "new int[]{}",
            "afterRotate(new int[]{}, 3)")
        .build(solutionCode);
  }
}
