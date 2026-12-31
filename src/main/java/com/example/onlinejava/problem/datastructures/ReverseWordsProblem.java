package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Reverse Words in a String problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ReverseWordsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static String reverseWords(String s)";

  /**
   * Returns the Reverse Words in a String problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Reverse Words in a String",
        Topic.STRINGS, Difficulty.MEDIUM)
        .slug("reverse-words")
        .description(
            "Return the words of s in reverse order, joined by single spaces. A word is a "
                + "run of non-space characters. s may have leading, trailing or repeated spaces; "
                + "the result must not.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Put the words in reverse order.",
                "Separate words with exactly one space.",
                "No leading or trailing spaces.",
                "Return \"\" if s has no words."
            ))
        .examples(
            List.of(
                "Input: \"the sky is blue\" → Output: \"blue is sky the\"",
                "Input: \"  hello world  \" → Output: \"world hello\"",
                "Input: \"a good   example\" → Output: \"example good a\""
            ))
        .hint(
            "Walk from the end of s: skip spaces, remember where a word ends, walk back to "
                + "where it starts, and append it to a StringBuilder.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Reverse Words in a String.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "\"blue is sky the\"",
            "reverseWords(\"the sky is blue\")")
        .test(
            "leading and trailing spaces",
            "\"world hello\"",
            "reverseWords(\"  hello world  \")")
        .test(
            "repeated spaces",
            "\"example good a\"",
            "reverseWords(\"a good   example\")")
        .test(
            "messy spacing",
            "\"Alice Loves Bob\"",
            "reverseWords(\"  Bob    Loves  Alice   \")")
        .test(
            "single word",
            "\"hello\"",
            "reverseWords(\"hello\")")
        .test(
            "single letter",
            "\"a\"",
            "reverseWords(\"a\")")
        .test(
            "punctuation stays with its word",
            "\"there! hi,\"",
            "reverseWords(\"hi, there!\")")
        .test(
            "only spaces",
            "\"\"",
            "reverseWords(\"   \")")
        .build(solutionCode);
  }
}
