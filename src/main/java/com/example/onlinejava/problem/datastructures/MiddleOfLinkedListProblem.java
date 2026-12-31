package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Middle of the Linked List problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MiddleOfLinkedListProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static Node middleNode(Node head)";

  /**
   * Returns the Middle of the Linked List problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Middle of the Linked List",
        Topic.LINKED_LISTS, Difficulty.EASY)
        .slug("middle-of-linked-list")
        .description(
            "Given the head of a non-empty singly linked list of Node objects (int val, "
                + "Node next), return its middle node. If the list has an even length, return the "
                + "second of the two middle nodes.")
        .methodSignature(SIGNATURE)
        .starterCode("""
            // Node is already defined for you, like this:
            //
            //   static class Node {
            //       int val;    // the value stored in this node
            //       Node next;  // the next node, or null at the end of the list
            //   }

            // Write your solution here
            """)
        .requirements(
            List.of(
                "Return the middle node itself, not a copy.",
                "For an even length, return the second middle node.",
                "The list has at least one node.",
                "Try to do it in one pass."
            ))
        .examples(
            List.of(
                "Input: 1 -> 2 -> 3 -> 4 -> 5 → Output: the node with 3",
                "Input: 1 -> 2 -> 3 -> 4 -> 5 -> 6 → Output: the node with 4"
            ))
        .hint(
            "Move a slow pointer one step and a fast pointer two steps at a time. When the "
                + "fast pointer reaches the end, the slow one is in the middle.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Middle of the Linked List.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers(HarnessSource.LINKED_LIST_HELPERS)
        .helpers("""
            // Checks the method returns a node of the list, not a new one.
            private static boolean returnsOriginalNode() {
                Node head = list(1, 2, 3);
                return middleNode(head) == head.next;
            }
            """)
        .test(
            "odd length",
            "List.of(3, 4, 5)",
            "values(middleNode(list(1, 2, 3, 4, 5)))")
        .test(
            "even length returns the second middle",
            "List.of(4, 5, 6)",
            "values(middleNode(list(1, 2, 3, 4, 5, 6)))")
        .test(
            "single node",
            "List.of(1)",
            "values(middleNode(list(1)))")
        .test(
            "two nodes",
            "List.of(2)",
            "values(middleNode(list(1, 2)))")
        .test(
            "three nodes",
            "List.of(2, 3)",
            "values(middleNode(list(1, 2, 3)))")
        .test(
            "returns a node of the list",
            "true",
            "returnsOriginalNode()")
        .build(solutionCode);
  }
}
