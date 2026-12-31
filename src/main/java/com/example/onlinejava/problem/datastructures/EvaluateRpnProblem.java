package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Evaluate Reverse Polish Notation problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class EvaluateRpnProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int evalRPN(String[] tokens)";

  /**
   * Returns the Evaluate Reverse Polish Notation problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Evaluate Reverse Polish Notation",
        Topic.STACKS_AND_QUEUES, Difficulty.MEDIUM)
        .slug("evaluate-rpn")
        .description(
            "Evaluate an arithmetic expression in Reverse Polish Notation, where every "
                + "operator comes after its two operands. Each token is an integer or one of +, "
                + "-, * and /. Division truncates toward zero, like Java's int division. The "
                + "expression is always valid.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Support +, -, * and /.",
                "The left operand comes first: \"5 3 -\" is 5 − 3.",
                "Division truncates toward zero.",
                "Numbers can be negative, like \"-11\"."
            ))
        .examples(
            List.of(
                "Input: [\"2\", \"1\", \"+\", \"3\", \"*\"] → Output: 9, because (2 + 1) × 3",
                "Input: [\"4\", \"13\", \"5\", \"/\", \"+\"] → Output: 6, because 4 + 13 / 5"
            ))
        .hint(
            "Push numbers onto a stack. For an operator, pop the right operand first, then "
                + "the left one, and push the result.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Evaluate Reverse Polish Notation.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "9",
            "evalRPN(new String[]{\"2\", \"1\", \"+\", \"3\", \"*\"})")
        .test(
            "division",
            "6",
            "evalRPN(new String[]{\"4\", \"13\", \"5\", \"/\", \"+\"})")
        .test(
            "longer expression",
            "22",
            "evalRPN(new String[]{\"10\", \"6\", \"9\", \"3\", \"+\", \"-11\", \"*\", "
                + "\"/\", \"*\", \"17\", \"+\", \"5\", \"+\"})")
        .test(
            "subtraction order",
            "2",
            "evalRPN(new String[]{\"5\", \"3\", \"-\"})")
        .test(
            "division truncates toward zero",
            "-3",
            "evalRPN(new String[]{\"7\", \"-2\", \"/\"})")
        .test(
            "single number",
            "42",
            "evalRPN(new String[]{\"42\"})")
        .test(
            "single negative number",
            "-7",
            "evalRPN(new String[]{\"-7\"})")
        .build(solutionCode);
  }
}
