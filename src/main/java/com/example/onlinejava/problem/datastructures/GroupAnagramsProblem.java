package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Group Anagrams problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class GroupAnagramsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static List<List<String>> groupAnagrams(String[] words)";

  /**
   * Returns the Group Anagrams problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Group Anagrams",
        Topic.HASHING, Difficulty.MEDIUM)
        .slug("group-anagrams")
        .description(
            "Group together the words that are anagrams of each other (same letters, same "
                + "counts). Return the groups in any order; the words inside a group can be in "
                + "any order too.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Every word appears in exactly one group.",
                "Two words share a group exactly when they are anagrams.",
                "Keep repeated words (each copy counts).",
                "Groups and the words inside them can be in any order."
            ))
        .examples(
            List.of(
                "Input: [\"eat\", \"tea\", \"tan\", \"ate\", \"nat\", \"bat\"] → Output: "
                    + "[[\"eat\", \"tea\", \"ate\"], [\"tan\", \"nat\"], [\"bat\"]]",
                "Input: [\"\"] → Output: [[\"\"]]"
            ))
        .hint(
            "Give every word a key that is the same for all its anagrams, such as its "
                + "letters sorted. Then use a Map from key to the list of words.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Group Anagrams.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .testAnyOrderDeep(
            "basic case",
            "List.of(List.of(\"eat\", \"tea\", \"ate\"), List.of(\"tan\", \"nat\"), "
                + "List.of(\"bat\"))",
            "groupAnagrams(new String[]{\"eat\", \"tea\", \"tan\", \"ate\", \"nat\", "
                + "\"bat\"})")
        .testAnyOrderDeep(
            "single empty word",
            "List.of(List.of(\"\"))",
            "groupAnagrams(new String[]{\"\"})")
        .testAnyOrderDeep(
            "single word",
            "List.of(List.of(\"a\"))",
            "groupAnagrams(new String[]{\"a\"})")
        .testAnyOrderDeep(
            "no anagrams",
            "List.of(List.of(\"abc\"), List.of(\"def\"))",
            "groupAnagrams(new String[]{\"abc\", \"def\"})")
        .testAnyOrderDeep(
            "repeated words stay",
            "List.of(List.of(\"ab\", \"ba\", \"ab\"))",
            "groupAnagrams(new String[]{\"ab\", \"ba\", \"ab\"})")
        .testAnyOrderDeep(
            "same letters, different counts",
            "List.of(List.of(\"aab\"), List.of(\"abb\"))",
            "groupAnagrams(new String[]{\"aab\", \"abb\"})")
        .testAnyOrderDeep(
            "different lengths",
            "List.of(List.of(\"a\"), List.of(\"aa\"))",
            "groupAnagrams(new String[]{\"a\", \"aa\"})")
        .testAnyOrderDeep(
            "no words",
            "List.of()",
            "groupAnagrams(new String[0])")
        .build(solutionCode);
  }
}
