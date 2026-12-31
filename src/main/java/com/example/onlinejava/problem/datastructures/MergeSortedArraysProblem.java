package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Merge K Sorted Arrays problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MergeSortedArraysProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] mergeKSorted(int[][] arrays)";

  /**
   * Returns the Merge K Sorted Arrays problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Merge K Sorted Arrays",
        Topic.HEAPS, Difficulty.MEDIUM)
        .slug("merge-k-sorted-arrays")
        .description(
            "Each row of arrays is sorted in ascending order. Merge all of them into one "
                + "sorted array and return it.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "The result holds every value from every row, sorted ascending.",
                "Keep duplicates.",
                "Rows can be empty, and there can be no rows at all.",
                "Aim for O(N log k) with a heap, where N is the total number of values."
            ))
        .examples(
            List.of(
                "Input: [[1, 4, 5], [1, 3, 4], [2, 6]] → Output: [1, 1, 2, 3, 4, 4, 5, 6]",
                "Input: [[], [2], []] → Output: [2]"
            ))
        .hint(
            "Keep a min-heap of one entry per row: {value, row, index}. Poll the smallest, "
                + "write it to the result, and push the next value from the same row.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Merge K Sorted Arrays.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "new int[]{1, 1, 2, 3, 4, 4, 5, 6}",
            "mergeKSorted(new int[][]{{1, 4, 5}, {1, 3, 4}, {2, 6}})")
        .test(
            "uneven rows",
            "new int[]{0, 1, 2, 3, 4, 5, 6, 7}",
            "mergeKSorted(new int[][]{{1}, {2, 3, 4, 5, 6}, {0, 7}})")
        .test(
            "negative values and duplicates",
            "new int[]{-3, -2, -2, -1, 0}",
            "mergeKSorted(new int[][]{{-2, -1}, {-2, 0}, {-3}})")
        .test(
            "empty rows",
            "new int[]{2}",
            "mergeKSorted(new int[][]{{}, {2}, {}})")
        .test(
            "single row",
            "new int[]{1, 2, 3}",
            "mergeKSorted(new int[][]{{1, 2, 3}})")
        .test(
            "no rows",
            "new int[]{}",
            "mergeKSorted(new int[][]{})")
        .build(solutionCode);
  }
}
