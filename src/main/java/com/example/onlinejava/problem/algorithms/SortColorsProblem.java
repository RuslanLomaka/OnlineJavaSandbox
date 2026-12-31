package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Sort Colors problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class SortColorsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static void sortColors(int[] colors)";

  /**
   * Returns the Sort Colors problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Sort Colors",
        Topic.SORTING, Difficulty.MEDIUM)
        .slug("sort-colors")
        .description(
            "colors contains only 0 (red), 1 (white) and 2 (blue). Sort it in place so that "
                + "all 0s come first, then all 1s, then all 2s, in a single pass and without a "
                + "built-in sort.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Sort colors in place.",
                "Do not use Arrays.sort() or any other built-in sort.",
                "Aim for one pass with O(1) extra space.",
                "Handle an empty array."
            ))
        .examples(
            List.of(
                "Input: [2, 0, 2, 1, 1, 0] → Output: [0, 0, 1, 1, 2, 2]",
                "Input: [2, 0, 1] → Output: [0, 1, 2]"
            ))
        .hint(
            "Keep three indexes: low (next place for a 0), mid (the value being looked at) "
                + "and high (next place for a 2). After swapping a 2 to high, look at mid again, "
                + "because the value that came back hasn't been checked.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Sort Colors.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers("""
            // Runs the user's method and returns the array it sorted.
            private static int[] afterSortColors(int... colors) {
                sortColors(colors);
                return colors;
            }
            """)
        .forbidBuiltInSort(
            "sorts in one pass, not with a built-in sort",
            "Your code calls a built-in sort (Arrays.sort, Collections.sort, List.sort or "
                + "sorted()); write the sorting yourself instead.")
        .test(
            "basic case",
            "new int[]{0, 0, 1, 1, 2, 2}",
            "afterSortColors(2, 0, 2, 1, 1, 0)")
        .test(
            "one of each",
            "new int[]{0, 1, 2}",
            "afterSortColors(2, 0, 1)")
        .test(
            "2s at both ends",
            "new int[]{1, 2, 2}",
            "afterSortColors(2, 1, 2)")
        .test(
            "0 at the end",
            "new int[]{0, 1, 2}",
            "afterSortColors(1, 2, 0)")
        .test(
            "no 1s",
            "new int[]{0, 0, 2, 2}",
            "afterSortColors(2, 0, 2, 0)")
        .test(
            "all the same",
            "new int[]{2, 2, 2}",
            "afterSortColors(2, 2, 2)")
        .test(
            "single value",
            "new int[]{1}",
            "afterSortColors(1)")
        .test(
            "empty array",
            "new int[]{}",
            "afterSortColors()")
        .build(solutionCode);
  }
}
