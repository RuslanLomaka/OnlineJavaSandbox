package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Generate Parentheses problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class GenerateParenthesesProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static List<String> generateParenthesis(int n)";

  /**
   * Returns the Generate Parentheses problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Generate Parentheses",
        Topic.RECURSION, Difficulty.MEDIUM)
        .slug("generate-parentheses")
        .description(
            "Return every string made of n pairs of parentheses that is balanced (every '(' "
                + "is closed by a later ')'), in any order.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Each string has n '(' and n ')' and is balanced.",
                "Return every such string exactly once, in any order.",
                "For n = 0, return [\"\"]."
            ))
        .examples(
            List.of(
                "Input: 3 → Output: [\"((()))\", \"(()())\", \"(())()\", \"()(())\", "
                    + "\"()()()\"]",
                "Input: 1 → Output: [\"()\"]"
            ))
        .hint(
            "Backtrack while building the string: you may add '(' while fewer than n are "
                + "open, and ')' while there are more '(' than ')' so far.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Generate Parentheses.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .testAnyOrder(
            "three pairs",
            "List.of(\"((()))\", \"(()())\", \"(())()\", \"()(())\", \"()()()\")",
            "generateParenthesis(3)")
        .testAnyOrder(
            "two pairs",
            "List.of(\"(())\", \"()()\")",
            "generateParenthesis(2)")
        .testAnyOrder(
            "one pair",
            "List.of(\"()\")",
            "generateParenthesis(1)")
        .testAnyOrder(
            "zero pairs",
            "List.of(\"\")",
            "generateParenthesis(0)")
        .test(
            "four pairs give 14 different strings",
            "14",
            "new HashSet<>(generateParenthesis(4)).size()")
        .test(
            "six pairs give 132 different strings",
            "132",
            "new HashSet<>(generateParenthesis(6)).size()")
        .build(solutionCode);
  }
}
