package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Decode String problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class DecodeStringProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static String decodeString(String s)";

  /**
   * Returns the Decode String problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Decode String",
        Topic.STACKS_AND_QUEUES, Difficulty.MEDIUM)
        .slug("decode-string")
        .description(
            "Decode a string in which k[text] means text repeated k times. Brackets can be "
                + "nested, k is a positive integer that can have several digits, and the input is "
                + "always valid.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "k[text] becomes text repeated k times.",
                "Brackets can be nested: 3[a2[c]] is \"accaccacc\".",
                "k can have more than one digit.",
                "Letters outside brackets are copied as they are."
            ))
        .examples(
            List.of(
                "Input: \"3[a]2[bc]\" → Output: \"aaabcbc\"",
                "Input: \"3[a2[c]]\" → Output: \"accaccacc\"",
                "Input: \"2[abc]3[cd]ef\" → Output: \"abcabccdcdcdef\""
            ))
        .hint(
            "Use two stacks: one for repeat counts and one for the text built so far. On "
                + "'[' push both and start fresh; on ']' pop them and append the repeated part.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Decode String.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "\"aaabcbc\"",
            "decodeString(\"3[a]2[bc]\")")
        .test(
            "nested",
            "\"accaccacc\"",
            "decodeString(\"3[a2[c]]\")")
        .test(
            "text after brackets",
            "\"abcabccdcdcdef\"",
            "decodeString(\"2[abc]3[cd]ef\")")
        .test(
            "text before brackets",
            "\"abcc\"",
            "decodeString(\"ab2[c]\")")
        .test(
            "multi-digit count",
            "\"aaaaaaaaaa\"",
            "decodeString(\"10[a]\")")
        .test(
            "deep nesting",
            "\"xxxxxxxx\"",
            "decodeString(\"2[2[2[x]]]\")")
        .test(
            "no brackets",
            "\"abc\"",
            "decodeString(\"abc\")")
        .test(
            "empty string",
            "\"\"",
            "decodeString(\"\")")
        .build(solutionCode);
  }
}
