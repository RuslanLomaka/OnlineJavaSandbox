package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Find First and Last Position of Element problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class FirstAndLastPositionProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] searchRange(int[] nums, int target)";

  /**
   * Returns the Find First and Last Position of Element problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Find First and Last Position of Element",
        Topic.SEARCHING, Difficulty.MEDIUM)
        .slug("first-and-last-position")
        .description(
            "nums is sorted in ascending order and can contain duplicates. Return the first "
                + "and last index of target as [first, last], or [-1, -1] if target is not there. "
                + "Use O(log n) time.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return [first, last] for a value that appears.",
                "Return [-1, -1] when target is missing.",
                "Use binary search: O(log n) time, even when target repeats many times."
            ))
        .examples(
            List.of(
                "Input: [5, 7, 7, 8, 8, 10], target = 8 → Output: [3, 4]",
                "Input: [5, 7, 7, 8, 8, 10], target = 6 → Output: [-1, -1]"
            ))
        .hint(
            "Run two binary searches. When you find target, record the index and keep "
                + "going: left for the first position, right for the last.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Find First and Last Position of Element.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "new int[]{3, 4}",
            "searchRange(new int[]{5, 7, 7, 8, 8, 10}, 8)")
        .test(
            "missing value",
            "new int[]{-1, -1}",
            "searchRange(new int[]{5, 7, 7, 8, 8, 10}, 6)")
        .test(
            "long run",
            "new int[]{1, 5}",
            "searchRange(new int[]{1, 4, 4, 4, 4, 4, 9}, 4)")
        .test(
            "all the same",
            "new int[]{0, 3}",
            "searchRange(new int[]{2, 2, 2, 2}, 2)")
        .test(
            "first element",
            "new int[]{0, 0}",
            "searchRange(new int[]{1, 2, 3}, 1)")
        .test(
            "last element",
            "new int[]{2, 2}",
            "searchRange(new int[]{1, 2, 3}, 3)")
        .test(
            "single value",
            "new int[]{0, 0}",
            "searchRange(new int[]{1}, 1)")
        .test(
            "empty array",
            "new int[]{-1, -1}",
            "searchRange(new int[]{}, 0)")
        .build(solutionCode);
  }
}
