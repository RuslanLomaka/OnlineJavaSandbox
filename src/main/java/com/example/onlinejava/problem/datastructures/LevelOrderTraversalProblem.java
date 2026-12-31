package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Binary Tree Level Order Traversal problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class LevelOrderTraversalProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static List<List<Integer>> levelOrder(TreeNode root)";

  /**
   * Returns the Binary Tree Level Order Traversal problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Binary Tree Level Order Traversal",
        Topic.TREES, Difficulty.MEDIUM)
        .slug("level-order-traversal")
        .description(
            "Return the values of a binary tree level by level: a list for each level, from "
                + "the root down, with each level's values from left to right. The tree is made "
                + "of TreeNode objects (int val, TreeNode left, TreeNode right).")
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
                "One inner list per level, starting with the root's level.",
                "Values inside a level go from left to right.",
                "Return an empty list for an empty tree."
            ))
        .examples(
            List.of(
                "Input (level order): [3, 9, 20, null, null, 15, 7] → Output: [[3], [9, "
                    + "20], [15, 7]]",
                "Input: [1] → Output: [[1]]"
            ))
        .hint(
            "Use a queue. At the start of each level, the queue holds exactly that level's "
                + "nodes: remember its size, take that many nodes out, and add their children.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Binary Tree Level Order Traversal.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers(HarnessSource.TREE_HELPERS)
        .test(
            "basic case",
            "List.of(List.of(3), List.of(9, 20), List.of(15, 7))",
            "levelOrder(tree(3, 9, 20, null, null, 15, 7))")
        .test(
            "full tree",
            "List.of(List.of(1), List.of(2, 3), List.of(4, 5, 6, 7))",
            "levelOrder(tree(1, 2, 3, 4, 5, 6, 7))")
        .test(
            "gaps in a level",
            "List.of(List.of(1), List.of(2, 3), List.of(4, 5))",
            "levelOrder(tree(1, 2, 3, null, 4, null, 5))")
        .test(
            "left-leaning chain",
            "List.of(List.of(1), List.of(2), List.of(3))",
            "levelOrder(tree(1, 2, null, 3))")
        .test(
            "single node",
            "List.of(List.of(1))",
            "levelOrder(tree(1))")
        .test(
            "empty tree",
            "List.of()",
            "levelOrder(tree())")
        .build(solutionCode);
  }
}
