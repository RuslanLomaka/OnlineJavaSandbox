package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Product of Array Except Self problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ProductExceptSelfProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[] productExceptSelf(int[] nums)";

  /**
   * Returns the Product of Array Except Self problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Product of Array Except Self",
        Topic.ARRAYS, Difficulty.MEDIUM)
        .slug("product-except-self")
        .description(
            "Return an array where answer[i] is the product of every value in nums except "
                + "nums[i]. Solve it without division, in O(n) time.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Do not use division.",
                "Run in O(n) time.",
                "Handle zeros in the input.",
                "nums has at least two values, and every product fits in an int."
            ))
        .examples(
            List.of(
                "Input: [1, 2, 3, 4] → Output: [24, 12, 8, 6]",
                "Input: [-1, 1, 0, -3, 3] → Output: [0, 0, 9, 0, 0]"
            ))
        .hint(
            "answer[i] is (the product of everything left of i) × (the product of "
                + "everything right of i). Fill in the left products in one pass and multiply by "
                + "the right products in a second pass from the end.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Product of Array Except Self.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "new int[]{24, 12, 8, 6}",
            "productExceptSelf(new int[]{1, 2, 3, 4})")
        .test(
            "one zero",
            "new int[]{0, 0, 9, 0, 0}",
            "productExceptSelf(new int[]{-1, 1, 0, -3, 3})")
        .test(
            "two zeros",
            "new int[]{0, 0, 0}",
            "productExceptSelf(new int[]{0, 4, 0})")
        .test(
            "zero first",
            "new int[]{6, 0, 0, 0}",
            "productExceptSelf(new int[]{0, 1, 2, 3})")
        .test(
            "two values",
            "new int[]{3, 2}",
            "productExceptSelf(new int[]{2, 3})")
        .test(
            "negative values",
            "new int[]{-3, 2, -6}",
            "productExceptSelf(new int[]{-2, 3, -1})")
        .test(
            "all ones",
            "new int[]{1, 1, 1, 1}",
            "productExceptSelf(new int[]{1, 1, 1, 1})")
        .build(solutionCode);
  }
}
