package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Climbing Stairs problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ClimbingStairsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int climbStairs(int n)";

  /**
   * Returns the Climbing Stairs problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Climbing Stairs",
        Topic.DYNAMIC_PROGRAMMING, Difficulty.EASY)
        .slug("climbing-stairs")
        .description(
            "You are climbing a staircase with n steps and can climb 1 or 2 steps at a "
                + "time. Return the number of distinct ways to reach the top. 1 ≤ n ≤ 45.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Each move is 1 or 2 steps.",
                "Different orders of moves count as different ways.",
                "n can be up to 45, so plain recursion is too slow."
            ))
        .examples(
            List.of(
                "Input: 2 → Output: 2 (1 + 1, or 2)",
                "Input: 3 → Output: 3 (1 + 1 + 1, 1 + 2, 2 + 1)"
            ))
        .hint(
            "The last move onto step n came from step n − 1 or step n − 2, so ways(n) = "
                + "ways(n − 1) + ways(n − 2). Compute it from the bottom up, keeping only the "
                + "last two values.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Climbing Stairs.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "one step",
            "1",
            "climbStairs(1)")
        .test(
            "two steps",
            "2",
            "climbStairs(2)")
        .test(
            "three steps",
            "3",
            "climbStairs(3)")
        .test(
            "four steps",
            "5",
            "climbStairs(4)")
        .test(
            "five steps",
            "8",
            "climbStairs(5)")
        .test(
            "ten steps",
            "89",
            "climbStairs(10)")
        .test(
            "forty-five steps",
            "1836311903",
            "climbStairs(45)")
        .build(solutionCode);
  }
}
