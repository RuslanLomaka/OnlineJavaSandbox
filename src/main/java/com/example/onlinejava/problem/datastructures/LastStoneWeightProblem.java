package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Last Stone Weight problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class LastStoneWeightProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int lastStoneWeight(int[] stones)";

  /**
   * Returns the Last Stone Weight problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Last Stone Weight",
        Topic.HEAPS, Difficulty.EASY)
        .slug("last-stone-weight")
        .description(
            "Each turn, take the two heaviest stones, x ≤ y, and smash them together. If x "
                + "= y both are destroyed; otherwise x is destroyed and y becomes y − x. Keep "
                + "going until at most one stone is left and return its weight, or 0 if none is "
                + "left.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Always smash the two heaviest stones.",
                "Equal stones destroy each other.",
                "Return 0 when no stone is left.",
                "Use a priority queue (heap) to find the heaviest stones quickly."
            ))
        .examples(
            List.of(
                "Input: [2, 7, 4, 1, 8, 1] → Output: 1",
                "Input: [1] → Output: 1"
            ))
        .hint(
            "Put every stone in a max-heap: new PriorityQueue<>(Collections.reverseOrder())."
                + " Poll twice, and offer the difference back if it isn't zero.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Last Stone Weight.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "1",
            "lastStoneWeight(new int[]{2, 7, 4, 1, 8, 1})")
        .test(
            "two different stones",
            "6",
            "lastStoneWeight(new int[]{10, 4})")
        .test(
            "two equal stones",
            "0",
            "lastStoneWeight(new int[]{3, 3})")
        .test(
            "three equal stones",
            "2",
            "lastStoneWeight(new int[]{2, 2, 2})")
        .test(
            "everything cancels",
            "0",
            "lastStoneWeight(new int[]{9, 3, 2, 10})")
        .test(
            "single stone",
            "1",
            "lastStoneWeight(new int[]{1})")
        .test(
            "no stones",
            "0",
            "lastStoneWeight(new int[]{})")
        .build(solutionCode);
  }
}
