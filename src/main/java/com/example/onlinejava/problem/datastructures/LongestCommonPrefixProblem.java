package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Longest Common Prefix problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class LongestCommonPrefixProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static String longestCommonPrefix(String[] words)";

  /**
   * Returns the Longest Common Prefix problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Longest Common Prefix",
        Topic.STRINGS, Difficulty.EASY)
        .slug("longest-common-prefix")
        .description(
            "Return the longest string that every word in words starts with, or \"\" if the "
                + "words share no prefix.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return the longest prefix shared by all words.",
                "Return \"\" if there is no common prefix or words is empty.",
                "Comparison is case-sensitive."
            ))
        .examples(
            List.of(
                "Input: [\"flower\", \"flow\", \"flight\"] → Output: \"fl\"",
                "Input: [\"dog\", \"racecar\", \"car\"] → Output: \"\""
            ))
        .hint(
            "Compare column by column: take the character at position i of the first word "
                + "and check it against every other word. Stop at the first mismatch or the end "
                + "of a word.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Longest Common Prefix.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "\"fl\"",
            "longestCommonPrefix(new String[]{\"flower\", \"flow\", \"flight\"})")
        .test(
            "no common prefix",
            "\"\"",
            "longestCommonPrefix(new String[]{\"dog\", \"racecar\", \"car\"})")
        .test(
            "middle word differs",
            "\"\"",
            "longestCommonPrefix(new String[]{\"prefix\", \"other\", \"prefixes\"})")
        .test(
            "shortest word is the prefix",
            "\"inter\"",
            "longestCommonPrefix(new String[]{\"interview\", \"inter\", \"internet\"})")
        .test(
            "single word",
            "\"alone\"",
            "longestCommonPrefix(new String[]{\"alone\"})")
        .test(
            "identical words",
            "\"same\"",
            "longestCommonPrefix(new String[]{\"same\", \"same\"})")
        .test(
            "one empty word",
            "\"\"",
            "longestCommonPrefix(new String[]{\"abc\", \"\"})")
        .test(
            "case-sensitive",
            "\"\"",
            "longestCommonPrefix(new String[]{\"Apple\", \"apple\"})")
        .test(
            "no words",
            "\"\"",
            "longestCommonPrefix(new String[0])")
        .build(solutionCode);
  }
}
