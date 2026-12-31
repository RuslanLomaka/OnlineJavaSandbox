package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Best Time to Buy and Sell Stock problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class BestTimeToBuySellStockProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int maxProfit(int[] prices)";

  /**
   * Returns the Best Time to Buy and Sell Stock problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Best Time to Buy and Sell Stock",
        Topic.GREEDY, Difficulty.EASY)
        .slug("best-time-to-buy-sell-stock")
        .description(
            "prices[i] is a stock's price on day i. Choose one day to buy and a later day "
                + "to sell. Return the largest profit you can make, or 0 if no profit is possible.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "You must buy before you sell.",
                "Buy and sell at most once.",
                "Return 0 if prices only fall, or there are fewer than two days.",
                "Aim for one pass."
            ))
        .examples(
            List.of(
                "Input: [7, 1, 5, 3, 6, 4] → Output: 5 (buy at 1, sell at 6)",
                "Input: [7, 6, 4, 3, 1] → Output: 0"
            ))
        .hint(
            "Walk through the days keeping the lowest price so far. Selling today would "
                + "earn today's price minus that lowest price; keep the best such profit.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Best Time to Buy and Sell Stock.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "5",
            "maxProfit(new int[]{7, 1, 5, 3, 6, 4})")
        .test(
            "prices only fall",
            "0",
            "maxProfit(new int[]{7, 6, 4, 3, 1})")
        .test(
            "lowest price after the highest",
            "5",
            "maxProfit(new int[]{3, 8, 1, 4})")
        .test(
            "later low wins",
            "6",
            "maxProfit(new int[]{2, 4, 1, 7})")
        .test(
            "two days",
            "1",
            "maxProfit(new int[]{1, 2})")
        .test(
            "single day",
            "0",
            "maxProfit(new int[]{5})")
        .test(
            "no days",
            "0",
            "maxProfit(new int[]{})")
        .build(solutionCode);
  }
}
