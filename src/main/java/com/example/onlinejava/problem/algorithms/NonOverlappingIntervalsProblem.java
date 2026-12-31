package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Non-overlapping Intervals problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class NonOverlappingIntervalsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int eraseOverlapIntervals(int[][] intervals)";

  /**
   * Returns the Non-overlapping Intervals problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Non-overlapping Intervals",
        Topic.GREEDY, Difficulty.MEDIUM)
        .slug("non-overlapping-intervals")
        .description(
            "Each interval is [start, end]. Return the fewest intervals you need to remove "
                + "so that the rest don't overlap. Intervals that only touch, like [1, 2] and [2, "
                + "3], don't overlap.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return how many intervals to remove, not which ones.",
                "Touching intervals do not overlap.",
                "The intervals can come in any order.",
                "Aim for O(n log n) time."
            ))
        .examples(
            List.of(
                "Input: [[1, 2], [2, 3], [3, 4], [1, 3]] → Output: 1 (remove [1, 3])",
                "Input: [[1, 2], [1, 2], [1, 2]] → Output: 2"
            ))
        .hint(
            "Sort the intervals by end. Walk through them keeping the end of the last "
                + "interval you kept; keep an interval if it starts at or after that end, "
                + "otherwise remove it.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Non-overlapping Intervals.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "1",
            "eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}, {3, 4}, {1, 3}})")
        .test(
            "identical intervals",
            "2",
            "eraseOverlapIntervals(new int[][]{{1, 2}, {1, 2}, {1, 2}})")
        .test(
            "one long interval covers others",
            "1",
            "eraseOverlapIntervals(new int[][]{{1, 10}, {2, 3}, {4, 5}})")
        .test(
            "mixed overlaps",
            "2",
            "eraseOverlapIntervals(new int[][]{{1, 100}, {11, 22}, {1, 11}, {2, 12}})")
        .test(
            "unsorted input",
            "1",
            "eraseOverlapIntervals(new int[][]{{5, 6}, {1, 3}, {2, 4}})")
        .test(
            "touching is fine",
            "0",
            "eraseOverlapIntervals(new int[][]{{1, 2}, {2, 3}})")
        .test(
            "no intervals",
            "0",
            "eraseOverlapIntervals(new int[][]{})")
        .build(solutionCode);
  }
}
