package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Invert Binary Tree problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class InvertBinaryTreeProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static TreeNode invertTree(TreeNode root)";

  /**
   * Returns the Invert Binary Tree problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Invert Binary Tree",
        Topic.TREES, Difficulty.EASY)
        .slug("invert-binary-tree")
        .description(
            "Invert a binary tree (mirror it left to right): at every node, swap the left "
                + "and right children. Return the root. The tree is made of TreeNode objects (int "
                + "val, TreeNode left, TreeNode right); root is null for an empty tree.")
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
                "Swap the children of every node, not only the root.",
                "Change the tree in place and return its root.",
                "Return null for an empty tree."
            ))
        .examples(
            List.of(
                "Input (level order): [4, 2, 7, 1, 3, 6, 9] → Output: [4, 7, 2, 9, 6, 3, 1]",
                "Input: [2, 1, 3] → Output: [2, 3, 1]"
            ))
        .hint(
            "Swap root.left and root.right, then invert both subtrees (recursively, or with "
                + "a queue of nodes to visit).")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Invert Binary Tree.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers(HarnessSource.TREE_HELPERS)
        .helpers("""
            // Checks the method returns the same root node it was given.
            private static boolean returnsSameRoot() {
                TreeNode root = tree(1, 2, 3);
                return invertTree(root) == root;
            }
            """)
        .test(
            "full tree",
            "Arrays.asList(4, 7, 2, 9, 6, 3, 1)",
            "levels(invertTree(tree(4, 2, 7, 1, 3, 6, 9)))")
        .test(
            "three nodes",
            "Arrays.asList(2, 3, 1)",
            "levels(invertTree(tree(2, 1, 3)))")
        .test(
            "only a left child",
            "Arrays.asList(1, null, 2)",
            "levels(invertTree(tree(1, 2)))")
        .test(
            "left-leaning chain",
            "Arrays.asList(1, null, 2, null, 3)",
            "levels(invertTree(tree(1, 2, null, 3)))")
        .test(
            "single node",
            "Arrays.asList(1)",
            "levels(invertTree(tree(1)))")
        .test(
            "empty tree",
            "List.of()",
            "levels(invertTree(tree()))")
        .test(
            "returns the same root",
            "true",
            "returnsSameRoot()")
        .build(solutionCode);
  }
}
