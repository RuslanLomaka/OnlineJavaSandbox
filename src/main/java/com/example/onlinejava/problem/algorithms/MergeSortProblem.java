package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Merge Sort problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MergeSortProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] mergeSort(int[] numbers)";

  /**
   * Returns the Merge Sort problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Merge Sort",
        Topic.SORTING, Difficulty.MEDIUM)
        .slug("merge-sort")
        .description(
            "Return a new array with the values of numbers sorted in ascending order, using "
                + "merge sort: split the array in half, sort each half (recursively), and merge "
                + "the two sorted halves.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return the values sorted in ascending order.",
                "Use merge sort; do not use Arrays.sort() or any other built-in sort.",
                "Handle negative numbers, duplicates and an empty array.",
                "You can call mergeSort recursively."
            ))
        .examples(
            List.of(
                "Input: [38, 27, 43, 3, 9, 82, 10] → Output: [3, 9, 10, 27, 38, 43, 82]",
                "Input: [] → Output: []"
            ))
        .hint(
            "An array of 0 or 1 values is already sorted. Otherwise sort copies of the left "
                + "and right halves (Arrays.copyOfRange), then merge them with two indexes.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Merge Sort.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .forbidBuiltInSort(
            "sorts with merge sort, not a built-in sort",
            "Your code calls a built-in sort (Arrays.sort, Collections.sort, List.sort or "
                + "sorted()); write the sorting yourself instead.")
        .test(
            "basic case",
            "new int[]{3, 9, 10, 27, 38, 43, 82}",
            "mergeSort(new int[]{38, 27, 43, 3, 9, 82, 10})")
        .test(
            "reversed",
            "new int[]{1, 2, 3, 4, 5, 6}",
            "mergeSort(new int[]{6, 5, 4, 3, 2, 1})")
        .test(
            "many duplicates",
            "new int[]{1, 1, 1, 2, 2, 2}",
            "mergeSort(new int[]{2, 1, 2, 1, 2, 1})")
        .test(
            "negative values",
            "new int[]{-9, -3, 0, 4}",
            "mergeSort(new int[]{0, -3, 4, -9})")
        .test(
            "two values",
            "new int[]{1, 2}",
            "mergeSort(new int[]{2, 1})")
        .test(
            "single value",
            "new int[]{7}",
            "mergeSort(new int[]{7})")
        .test(
            "empty array",
            "new int[]{}",
            "mergeSort(new int[]{})")
        .build(solutionCode);
  }
}
