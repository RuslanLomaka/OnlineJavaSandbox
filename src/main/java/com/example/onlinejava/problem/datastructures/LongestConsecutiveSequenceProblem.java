package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Longest Consecutive Sequence problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class LongestConsecutiveSequenceProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int longestConsecutive(int[] nums)";

  /**
   * Returns the Longest Consecutive Sequence problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Longest Consecutive Sequence",
        Topic.HASHING, Difficulty.MEDIUM)
        .slug("longest-consecutive-sequence")
        .description(
            "Return the length of the longest run of consecutive integers (like 4, 5, 6, 7) "
                + "that can be formed from the values in nums. The values can be in any order and "
                + "duplicates count once. Aim for O(n) time.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Values can appear in any order.",
                "Duplicates count only once.",
                "Return 0 for an empty array.",
                "Aim for O(n) time (no sorting)."
            ))
        .examples(
            List.of(
                "Input: [100, 4, 200, 1, 3, 2] → Output: 4 (1, 2, 3, 4)",
                "Input: [0, 3, 7, 2, 5, 8, 4, 6, 0, 1] → Output: 9"
            ))
        .hint(
            "Put every value in a HashSet. Only start counting from a value v when v − 1 is "
                + "not in the set; that v is the start of a run.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Longest Consecutive Sequence.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "4",
            "longestConsecutive(new int[]{100, 4, 200, 1, 3, 2})")
        .test(
            "long run with a duplicate",
            "9",
            "longestConsecutive(new int[]{0, 3, 7, 2, 5, 8, 4, 6, 0, 1})")
        .test(
            "duplicates in the middle",
            "3",
            "longestConsecutive(new int[]{1, 2, 2, 3})")
        .test(
            "negative values",
            "3",
            "longestConsecutive(new int[]{-1, -2, 0, 2})")
        .test(
            "two runs",
            "4",
            "longestConsecutive(new int[]{10, 5, 12, 3, 11, 4, 13})")
        .test(
            "no neighbours",
            "1",
            "longestConsecutive(new int[]{10, 30, 20})")
        .test(
            "single value",
            "1",
            "longestConsecutive(new int[]{5})")
        .test(
            "empty array",
            "0",
            "longestConsecutive(new int[]{})")
        .build(solutionCode);
  }
}
