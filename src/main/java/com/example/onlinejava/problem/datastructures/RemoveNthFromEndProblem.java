package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Remove Nth Node From End of List problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class RemoveNthFromEndProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static Node removeNthFromEnd(Node head, int n)";

  /**
   * Returns the Remove Nth Node From End of List problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Remove Nth Node From End of List",
        Topic.LINKED_LISTS, Difficulty.MEDIUM)
        .slug("remove-nth-from-end")
        .description(
            "Remove the n-th node from the end of a singly linked list of Node objects (int "
                + "val, Node next) and return the head of the changed list. n is between 1 and "
                + "the list's length.")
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
                "n = 1 means the last node.",
                "Removing the first node changes the head; return the new one.",
                "Removing the only node returns null.",
                "Try to do it in one pass."
            ))
        .examples(
            List.of(
                "Input: 1 -> 2 -> 3 -> 4 -> 5, n = 2 → Output: 1 -> 2 -> 3 -> 5",
                "Input: 1, n = 1 → Output: empty list"
            ))
        .hint(
            "Put a dummy node before the head. Move a fast pointer n steps ahead, then move "
                + "fast and slow together until fast is on the last node; slow is just before the "
                + "node to remove.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Remove Nth Node From End of List.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers(HarnessSource.LINKED_LIST_HELPERS)
        .test(
            "basic case",
            "List.of(1, 2, 3, 5)",
            "values(removeNthFromEnd(list(1, 2, 3, 4, 5), 2))")
        .test(
            "remove the last node",
            "List.of(1)",
            "values(removeNthFromEnd(list(1, 2), 1))")
        .test(
            "remove the head",
            "List.of(2)",
            "values(removeNthFromEnd(list(1, 2), 2))")
        .test(
            "remove the head of a longer list",
            "List.of(20, 30, 40)",
            "values(removeNthFromEnd(list(10, 20, 30, 40), 4))")
        .test(
            "remove the middle",
            "List.of(1, 3)",
            "values(removeNthFromEnd(list(1, 2, 3), 2))")
        .test(
            "remove the only node",
            "List.of()",
            "values(removeNthFromEnd(list(1), 1))")
        .build(solutionCode);
  }
}
