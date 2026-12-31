package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Search Insert Position problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class SearchInsertPositionProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int searchInsert(int[] nums, int target)";

  /**
   * Returns the Search Insert Position problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Search Insert Position",
        Topic.SEARCHING, Difficulty.EASY)
        .slug("search-insert-position")
        .description(
            "nums is sorted in ascending order and has no duplicates. Return the index of "
                + "target if it is there; otherwise return the index where it would be inserted "
                + "to keep nums sorted. Use O(log n) time.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return target's index if it is found.",
                "Otherwise return where it would be inserted.",
                "Return 0 for an empty array.",
                "Use binary search: O(log n) time."
            ))
        .examples(
            List.of(
                "Input: [1, 3, 5, 6], target = 5 → Output: 2",
                "Input: [1, 3, 5, 6], target = 2 → Output: 1",
                "Input: [1, 3, 5, 6], target = 7 → Output: 4"
            ))
        .hint(
            "Search for the first index whose value is ≥ target. Keep lo = 0 and hi = "
                + "nums.length; while lo < hi, check mid and move lo or hi. lo is the answer.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Search Insert Position.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "found",
            "2",
            "searchInsert(new int[]{1, 3, 5, 6}, 5)")
        .test(
            "insert in the middle",
            "1",
            "searchInsert(new int[]{1, 3, 5, 6}, 2)")
        .test(
            "insert at the end",
            "4",
            "searchInsert(new int[]{1, 3, 5, 6}, 7)")
        .test(
            "insert at the start",
            "0",
            "searchInsert(new int[]{1, 3, 5, 6}, 0)")
        .test(
            "negative values",
            "1",
            "searchInsert(new int[]{-5, -2, 0, 8}, -3)")
        .test(
            "single value, found",
            "0",
            "searchInsert(new int[]{4}, 4)")
        .test(
            "single value, insert after",
            "1",
            "searchInsert(new int[]{4}, 5)")
        .test(
            "empty array",
            "0",
            "searchInsert(new int[]{}, 3)")
        .build(solutionCode);
  }
}
