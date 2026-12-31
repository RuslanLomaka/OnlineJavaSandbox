package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Permutations problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class PermutationsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static List<List<Integer>> permute(int[] nums)";

  /**
   * Returns the Permutations problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Permutations",
        Topic.RECURSION, Difficulty.MEDIUM)
        .slug("permutations")
        .description(
            "nums contains distinct integers. Return every possible ordering (permutation) "
                + "of them, in any order.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return all n! orderings, each exactly once.",
                "The order of the permutations in the result doesn't matter.",
                "For an empty array, return one empty permutation: [[]].",
                "You can call permute recursively."
            ))
        .examples(
            List.of(
                "Input: [1, 2, 3] → Output: [[1, 2, 3], [1, 3, 2], [2, 1, 3], [2, 3, 1], "
                    + "[3, 1, 2], [3, 2, 1]]",
                "Input: [0, 1] → Output: [[0, 1], [1, 0]]"
            ))
        .hint(
            "Pick each value in turn to go first, then put every permutation of the "
                + "remaining values after it. Or backtrack: build one ordering in a list, trying "
                + "each unused value at the next position and undoing the choice afterwards.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Permutations.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .testAnyOrder(
            "three values",
            "List.of(List.of(1, 2, 3), List.of(1, 3, 2), List.of(2, 1, 3), List.of(2, 3, "
                + "1), List.of(3, 1, 2), List.of(3, 2, 1))",
            "permute(new int[]{1, 2, 3})")
        .testAnyOrder(
            "two values",
            "List.of(List.of(0, 1), List.of(1, 0))",
            "permute(new int[]{0, 1})")
        .testAnyOrder(
            "negative values",
            "List.of(List.of(-1, 5), List.of(5, -1))",
            "permute(new int[]{-1, 5})")
        .testAnyOrder(
            "single value",
            "List.of(List.of(1))",
            "permute(new int[]{1})")
        .testAnyOrder(
            "empty array",
            "List.of(List.of())",
            "permute(new int[]{})")
        .test(
            "five values give 120 different orderings",
            "120",
            "new HashSet<>(permute(new int[]{1, 2, 3, 4, 5})).size()")
        .build(solutionCode);
  }
}
