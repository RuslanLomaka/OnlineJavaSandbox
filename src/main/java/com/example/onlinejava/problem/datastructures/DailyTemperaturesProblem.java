package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Daily Temperatures problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class DailyTemperaturesProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] dailyTemperatures(int[] temperatures)";

  /**
   * Returns the Daily Temperatures problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Daily Temperatures",
        Topic.STACKS_AND_QUEUES, Difficulty.MEDIUM)
        .slug("daily-temperatures")
        .description(
            "For each day in temperatures, return how many days you have to wait until a "
                + "warmer day, or 0 if no warmer day comes.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "answer[i] is the number of days until a strictly warmer temperature.",
                "Use 0 when no warmer day follows.",
                "Equal temperatures are not warmer.",
                "Aim for O(n) time."
            ))
        .examples(
            List.of(
                "Input: [73, 74, 75, 71, 69, 72, 76, 73] → Output: [1, 1, 4, 2, 1, 1, 0, 0]",
                "Input: [30, 40, 50, 60] → Output: [1, 1, 1, 0]"
            ))
        .hint(
            "Keep a stack of indexes of days still waiting for a warmer day. When today is "
                + "warmer than the day on top, pop it and record the wait.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Daily Temperatures.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "new int[]{1, 1, 4, 2, 1, 1, 0, 0}",
            "dailyTemperatures(new int[]{73, 74, 75, 71, 69, 72, 76, 73})")
        .test(
            "rising",
            "new int[]{1, 1, 1, 0}",
            "dailyTemperatures(new int[]{30, 40, 50, 60})")
        .test(
            "falling",
            "new int[]{0, 0, 0}",
            "dailyTemperatures(new int[]{90, 80, 70})")
        .test(
            "equal is not warmer",
            "new int[]{0, 0, 0}",
            "dailyTemperatures(new int[]{50, 50, 50})")
        .test(
            "long wait",
            "new int[]{4, 3, 2, 1, 0}",
            "dailyTemperatures(new int[]{70, 60, 60, 60, 80})")
        .test(
            "single day",
            "new int[]{0}",
            "dailyTemperatures(new int[]{42})")
        .test(
            "no days",
            "new int[]{}",
            "dailyTemperatures(new int[]{})")
        .build(solutionCode);
  }
}
