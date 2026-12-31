package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Longest Repeating Character Replacement problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class LongestRepeatingReplacementProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int characterReplacement(String s, int k)";

  /**
   * Returns the Longest Repeating Character Replacement problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Longest Repeating Character Replacement",
        Topic.SLIDING_WINDOW, Difficulty.MEDIUM)
        .slug("longest-repeating-replacement")
        .description(
            "s contains uppercase letters A–Z. You may change at most k characters to any "
                + "other uppercase letter. Return the length of the longest run of one repeated "
                + "letter you can end up with.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Change at most k characters.",
                "The run must be consecutive characters of one letter.",
                "Return 0 for an empty string.",
                "Aim for O(n) time."
            ))
        .examples(
            List.of(
                "Input: s = \"ABAB\", k = 2 → Output: 4",
                "Input: s = \"AABABBA\", k = 1 → Output: 4 (change the middle A to get "
                    + "\"BBBB\")"
            ))
        .hint(
            "Slide a window and count its letters. The window is fine while its length "
                + "minus the count of its most common letter is at most k; otherwise move its "
                + "left edge.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Longest Repeating Character Replacement.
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
            "characterReplacement(\"ABAB\", 2)")
        .test(
            "one change",
            "4",
            "characterReplacement(\"AABABBA\", 1)")
        .test(
            "no changes allowed",
            "3",
            "characterReplacement(\"AABBBA\", 0)")
        .test(
            "all different",
            "2",
            "characterReplacement(\"ABCDE\", 1)")
        .test(
            "k covers everything",
            "4",
            "characterReplacement(\"ABCD\", 4)")
        .test(
            "already one letter",
            "4",
            "characterReplacement(\"AAAA\", 2)")
        .test(
            "single letter",
            "1",
            "characterReplacement(\"A\", 0)")
        .test(
            "empty string",
            "0",
            "characterReplacement(\"\", 2)")
        .build(solutionCode);
  }
}
