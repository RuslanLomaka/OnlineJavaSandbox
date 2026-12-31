package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Insertion Sort problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class InsertionSortProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static void insertionSort(int[] numbers)";

  /**
   * Returns the Insertion Sort problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Insertion Sort",
        Topic.SORTING, Difficulty.EASY)
        .slug("insertion-sort")
        .description(
            "Sort the array in ascending order in place using insertion sort: grow a sorted "
                + "part at the front of the array by taking the next value and shifting larger "
                + "values one place to the right until it fits.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Sort numbers in place, in ascending order.",
                "Use insertion sort; do not use Arrays.sort() or any other built-in sort.",
                "Handle negative numbers, duplicates and an empty array."
            ))
        .examples(
            List.of(
                "Input: [5, 2, 4, 6, 1, 3] → Output: [1, 2, 3, 4, 5, 6]",
                "Input: [3, -1, 3, 0] → Output: [-1, 0, 3, 3]"
            ))
        .hint(
            "For each i from 1, save numbers[i]. Walk j left from i − 1 while numbers[j] is "
                + "larger, moving each one a place right, then drop the saved value into the gap.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Insertion Sort.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers("""
            // Runs the user's method and returns the array it sorted.
            private static int[] afterInsertionSort(int... numbers) {
                insertionSort(numbers);
                return numbers;
            }
            """)
        .forbidBuiltInSort(
            "sorts with insertion sort, not a built-in sort",
            "Your code calls a built-in sort (Arrays.sort, Collections.sort, List.sort or "
                + "sorted()); write the sorting yourself instead.")
        .test(
            "basic case",
            "new int[]{1, 2, 3, 4, 5, 6}",
            "afterInsertionSort(5, 2, 4, 6, 1, 3)")
        .test(
            "already sorted",
            "new int[]{1, 2, 3, 4}",
            "afterInsertionSort(1, 2, 3, 4)")
        .test(
            "reversed",
            "new int[]{1, 2, 3, 4, 5}",
            "afterInsertionSort(5, 4, 3, 2, 1)")
        .test(
            "negative values and duplicates",
            "new int[]{-1, -1, 0, 3, 3}",
            "afterInsertionSort(3, -1, 3, 0, -1)")
        .test(
            "extreme values",
            "new int[]{Integer.MIN_VALUE, 0, Integer.MAX_VALUE}",
            "afterInsertionSort(Integer.MAX_VALUE, 0, Integer.MIN_VALUE)")
        .test(
            "single value",
            "new int[]{7}",
            "afterInsertionSort(7)")
        .test(
            "empty array",
            "new int[]{}",
            "afterInsertionSort()")
        .build(solutionCode);
  }
}
