package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Valid Anagram problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ValidAnagramProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static boolean isAnagram(String s, String t)";

  /**
   * Returns the Valid Anagram problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Valid Anagram",
        Topic.STRINGS, Difficulty.EASY)
        .slug("valid-anagram")
        .description(
            "Return true if t is an anagram of s: it uses exactly the same letters, each "
                + "the same number of times, in any order. Both strings contain only lowercase "
                + "letters a–z.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Every letter must appear the same number of times in s and t.",
                "Strings of different lengths are never anagrams.",
                "Two empty strings are anagrams.",
                "Aim for O(n) time."
            ))
        .examples(
            List.of(
                "Input: s = \"anagram\", t = \"nagaram\" → Output: true",
                "Input: s = \"rat\", t = \"car\" → Output: false"
            ))
        .hint(
            "Count each letter in an int[26]: add 1 for every letter of s, subtract 1 for "
                + "every letter of t, and check that every count is back to 0.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Valid Anagram.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic anagram",
            "true",
            "isAnagram(\"anagram\", \"nagaram\")")
        .test(
            "not an anagram",
            "false",
            "isAnagram(\"rat\", \"car\")")
        .test(
            "listen and silent",
            "true",
            "isAnagram(\"listen\", \"silent\")")
        .test(
            "same letters, different counts",
            "false",
            "isAnagram(\"aab\", \"abb\")")
        .test(
            "different lengths",
            "false",
            "isAnagram(\"a\", \"ab\")")
        .test(
            "identical strings",
            "true",
            "isAnagram(\"abc\", \"abc\")")
        .test(
            "two empty strings",
            "true",
            "isAnagram(\"\", \"\")")
        .build(solutionCode);
  }
}
