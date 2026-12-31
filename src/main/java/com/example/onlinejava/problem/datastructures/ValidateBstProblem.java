package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Validate Binary Search Tree problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ValidateBstProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static boolean isValidBST(TreeNode root)";

  /**
   * Returns the Validate Binary Search Tree problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Validate Binary Search Tree",
        Topic.TREES, Difficulty.MEDIUM)
        .slug("validate-bst")
        .description(
            "Return true if the binary tree is a valid binary search tree: for every node, "
                + "all values in its left subtree are strictly smaller and all values in its "
                + "right subtree strictly larger. Values can be any int. The tree is made of "
                + "TreeNode objects (int val, TreeNode left, TreeNode right).")
        .methodSignature(SIGNATURE)
        .starterCode("""
            // TreeNode is already defined for you, like this:
            //
            //   static class TreeNode {
            //       int val;         // the value stored in this node
            //       TreeNode left;   // the left child, or null
            //       TreeNode right;  // the right child, or null
            //   }

            // Write your solution here
            """)
        .requirements(
            List.of(
                "Compare against every ancestor, not only the parent.",
                "Equal values are not allowed.",
                "Values can be any int, including Integer.MIN_VALUE and Integer.MAX_VALUE.",
                "An empty tree is valid."
            ))
        .examples(
            List.of(
                "Input (level order): [2, 1, 3] → Output: true",
                "Input: [5, 1, 4, null, null, 3, 6] → Output: false (4 is in 5's right "
                    + "subtree)",
                "Input: [5, 4, 6, null, null, 3, 7] → Output: false (3 is in 5's right "
                    + "subtree)"
            ))
        .hint(
            "An in-order traversal (left, node, right) of a valid BST visits values in "
                + "strictly increasing order. Walk it with a stack and compare each value with "
                + "the previous one.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Validate Binary Search Tree.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers(HarnessSource.TREE_HELPERS)
        .test(
            "valid tree",
            "true",
            "isValidBST(tree(2, 1, 3))")
        .test(
            "invalid right child",
            "false",
            "isValidBST(tree(5, 1, 4, null, null, 3, 6))")
        .test(
            "violation deeper down",
            "false",
            "isValidBST(tree(5, 4, 6, null, null, 3, 7))")
        .test(
            "larger valid tree",
            "true",
            "isValidBST(tree(8, 4, 12, 2, 6, 10, 14))")
        .test(
            "equal values",
            "false",
            "isValidBST(tree(2, 2))")
        .test(
            "extreme values",
            "true",
            "isValidBST(tree(Integer.MIN_VALUE, null, Integer.MAX_VALUE))")
        .test(
            "single node",
            "true",
            "isValidBST(tree(Integer.MAX_VALUE))")
        .test(
            "empty tree",
            "true",
            "isValidBST(tree())")
        .build(solutionCode);
  }
}
