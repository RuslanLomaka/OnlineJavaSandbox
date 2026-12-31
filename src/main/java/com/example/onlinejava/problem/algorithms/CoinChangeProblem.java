package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Coin Change problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class CoinChangeProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int coinChange(int[] coins, int amount)";

  /**
   * Returns the Coin Change problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Coin Change",
        Topic.DYNAMIC_PROGRAMMING, Difficulty.MEDIUM)
        .slug("coin-change")
        .description(
            "Given coin values and an amount, return the fewest coins that add up to "
                + "amount, using any number of each coin. Return -1 if the amount cannot be made.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Each coin value can be used any number of times.",
                "Return -1 if the amount cannot be made exactly.",
                "An amount of 0 needs 0 coins.",
                "Taking the largest coin first doesn't always give the fewest coins."
            ))
        .examples(
            List.of(
                "Input: coins = [1, 2, 5], amount = 11 → Output: 3 (5 + 5 + 1)",
                "Input: coins = [2], amount = 3 → Output: -1",
                "Input: coins = [1, 3, 4], amount = 6 → Output: 2 (3 + 3)"
            ))
        .hint(
            "Let dp[a] be the fewest coins for amount a, with dp[0] = 0. For each a, try "
                + "every coin c ≤ a: dp[a] = min(dp[a], dp[a − c] + 1).")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Coin Change.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "3",
            "coinChange(new int[]{1, 2, 5}, 11)")
        .test(
            "largest coin first is not best",
            "2",
            "coinChange(new int[]{1, 3, 4}, 6)")
        .test(
            "unsorted coins",
            "4",
            "coinChange(new int[]{2, 5, 10, 1}, 27)")
        .test(
            "larger amount",
            "20",
            "coinChange(new int[]{186, 419, 83, 408}, 6249)")
        .test(
            "impossible",
            "-1",
            "coinChange(new int[]{2}, 3)")
        .test(
            "impossible with several coins",
            "-1",
            "coinChange(new int[]{5, 10}, 3)")
        .test(
            "amount zero",
            "0",
            "coinChange(new int[]{1}, 0)")
        .test(
            "same coin twice",
            "2",
            "coinChange(new int[]{1}, 2)")
        .build(solutionCode);
  }
}
