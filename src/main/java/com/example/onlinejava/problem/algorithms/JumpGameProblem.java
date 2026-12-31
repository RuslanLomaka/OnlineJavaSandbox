package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Jump Game problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class JumpGameProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static boolean canJump(int[] nums)";

  /**
   * Returns the Jump Game problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Jump Game",
        Topic.GREEDY, Difficulty.MEDIUM)
        .slug("jump-game")
        .description(
            "You start at index 0. nums[i] is the longest jump you can make from index i "
                + "(you can also jump shorter). Return true if you can reach the last index.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "From index i you can jump to any index from i + 1 to i + nums[i].",
                "Return true if the last index can be reached.",
                "An array of one element is already at the end.",
                "Aim for one pass."
            ))
        .examples(
            List.of(
                "Input: [2, 3, 1, 1, 4] → Output: true",
                "Input: [3, 2, 1, 0, 4] → Output: false (every path gets stuck at index 3)"
            ))
        .hint(
            "Keep the farthest index you can reach so far. Walk forward; if you ever stand "
                + "past that farthest index, you are stuck. Otherwise update it with i + nums[i].")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Jump Game.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "true",
            "canJump(new int[]{2, 3, 1, 1, 4})")
        .test(
            "stuck on a zero",
            "false",
            "canJump(new int[]{3, 2, 1, 0, 4})")
        .test(
            "shorter jump is better",
            "true",
            "canJump(new int[]{2, 5, 0, 0})")
        .test(
            "one big jump",
            "true",
            "canJump(new int[]{5, 0, 0, 0, 0, 0})")
        .test(
            "zero at the end is fine",
            "true",
            "canJump(new int[]{2, 0, 0})")
        .test(
            "zero in the way",
            "false",
            "canJump(new int[]{1, 1, 0, 1})")
        .test(
            "zero at the start",
            "false",
            "canJump(new int[]{0, 1})")
        .test(
            "single element",
            "true",
            "canJump(new int[]{0})")
        .build(solutionCode);
  }
}
