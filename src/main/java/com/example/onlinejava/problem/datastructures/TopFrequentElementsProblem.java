package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Top K Frequent Elements problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class TopFrequentElementsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] topKFrequent(int[] nums, int k)";

  /**
   * Returns the Top K Frequent Elements problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Top K Frequent Elements",
        Topic.HEAPS, Difficulty.MEDIUM)
        .slug("top-k-frequent")
        .description(
            "Return the k values that appear most often in nums, in any order. The answer "
                + "is guaranteed to be unique.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Return exactly k distinct values.",
                "They are the k most frequent values.",
                "The order of the result doesn't matter.",
                "Aim for better than O(n log n), for example with a heap of size k."
            ))
        .examples(
            List.of(
                "Input: [1, 1, 1, 2, 2, 3], k = 2 → Output: [1, 2]",
                "Input: [1], k = 1 → Output: [1]"
            ))
        .hint(
            "Count each value with a HashMap. Then keep a min-heap of at most k values "
                + "ordered by count, removing the least frequent whenever it grows past k.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Top K Frequent Elements.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .testAnyOrder(
            "basic case",
            "new int[]{1, 2}",
            "topKFrequent(new int[]{1, 1, 1, 2, 2, 3}, 2)")
        .testAnyOrder(
            "k is one",
            "new int[]{5}",
            "topKFrequent(new int[]{5, 3, 5, 3, 5}, 1)")
        .testAnyOrder(
            "spread of counts",
            "new int[]{8, 9, 10}",
            "topKFrequent(new int[]{7, 8, 8, 9, 9, 9, 10, 10, 10, 10}, 3)")
        .testAnyOrder(
            "negative values",
            "new int[]{-1, 2}",
            "topKFrequent(new int[]{-1, -1, 2, -1, 2, 3}, 2)")
        .testAnyOrder(
            "k equals the number of distinct values",
            "new int[]{4, 5}",
            "topKFrequent(new int[]{4, 4, 5}, 2)")
        .testAnyOrder(
            "single value",
            "new int[]{1}",
            "topKFrequent(new int[]{1}, 1)")
        .build(solutionCode);
  }
}
