package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Contains Duplicate problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ContainsDuplicateProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static boolean containsDuplicate(int[] nums)";

  /**
   * Returns the Contains Duplicate problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Contains Duplicate",
        Topic.HASHING, Difficulty.EASY)
        .slug("contains-duplicate")
        .description(
            "Return true if any value appears at least twice in nums, and false if every "
                + "value is distinct.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return true as soon as some value appears twice.",
                "Duplicates can be anywhere, not only next to each other.",
                "An empty array has no duplicates.",
                "Aim for O(n) time."
            ))
        .examples(
            List.of(
                "Input: [1, 2, 3, 1] → Output: true",
                "Input: [1, 2, 3, 4] → Output: false"
            ))
        .hint(
            "Add each value to a HashSet. Set.add returns false if the value was already "
                + "there.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Contains Duplicate.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic duplicate",
            "true",
            "containsDuplicate(new int[]{1, 2, 3, 1})")
        .test(
            "all distinct",
            "false",
            "containsDuplicate(new int[]{1, 2, 3, 4})")
        .test(
            "many duplicates",
            "true",
            "containsDuplicate(new int[]{1, 1, 1, 3, 3, 4, 3, 2, 4, 2})")
        .test(
            "duplicates far apart",
            "true",
            "containsDuplicate(new int[]{5, 1, 2, 3, 4, 5})")
        .test(
            "negative values",
            "true",
            "containsDuplicate(new int[]{-1, -2, -1})")
        .test(
            "extreme values",
            "false",
            "containsDuplicate(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE})")
        .test(
            "single value",
            "false",
            "containsDuplicate(new int[]{7})")
        .test(
            "empty array",
            "false",
            "containsDuplicate(new int[]{})")
        .build(solutionCode);
  }
}
