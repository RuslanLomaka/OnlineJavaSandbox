package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Move Zeroes problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MoveZeroesProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static void moveZeroes(int[] nums)";

  /**
   * Returns the Move Zeroes problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Move Zeroes",
        Topic.ARRAYS, Difficulty.EASY)
        .slug("move-zeroes")
        .description(
            "Given an array of integers, move every 0 to the end of the array in place, "
                + "keeping the non-zero values in their original order.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Change nums in place; the method returns nothing.",
                "Keep the non-zero values in the order they appear.",
                "All zeros end up after the last non-zero value.",
                "Use O(1) extra space: no second array."
            ))
        .examples(
            List.of(
                "Input: [0, 1, 0, 3, 12] → Output: [1, 3, 12, 0, 0]",
                "Input: [0] → Output: [0]",
                "Input: [4, 2, 0] → Output: [4, 2, 0]"
            ))
        .hint(
            "Keep a write index for where the next non-zero value goes. Copy each non-zero "
                + "value there, then fill the rest of the array with zeros.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Move Zeroes.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers("""
            // Runs the user's method and returns the array it changed.
            private static int[] afterMoveZeroes(int... nums) {
                moveZeroes(nums);
                return nums;
            }
            """)
        .test(
            "basic case",
            "new int[]{1, 3, 12, 0, 0}",
            "afterMoveZeroes(0, 1, 0, 3, 12)")
        .test(
            "single zero",
            "new int[]{0}",
            "afterMoveZeroes(0)")
        .test(
            "no zeros",
            "new int[]{4, 2, 7}",
            "afterMoveZeroes(4, 2, 7)")
        .test(
            "all zeros",
            "new int[]{0, 0, 0}",
            "afterMoveZeroes(0, 0, 0)")
        .test(
            "zeros already at the end",
            "new int[]{1, 2, 0, 0}",
            "afterMoveZeroes(1, 2, 0, 0)")
        .test(
            "keeps the order of negative values",
            "new int[]{-1, 5, -3, 0, 0}",
            "afterMoveZeroes(0, -1, 0, 5, -3)")
        .test(
            "empty array",
            "new int[]{}",
            "afterMoveZeroes()")
        .build(solutionCode);
  }
}
