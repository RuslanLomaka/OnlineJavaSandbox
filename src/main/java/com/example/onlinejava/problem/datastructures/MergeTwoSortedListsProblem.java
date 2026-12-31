package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Merge Two Sorted Lists problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class MergeTwoSortedListsProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static Node mergeTwoLists(Node first, Node second)";

  /**
   * Returns the Merge Two Sorted Lists problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Merge Two Sorted Lists",
        Topic.LINKED_LISTS, Difficulty.EASY)
        .slug("merge-two-sorted-lists")
        .description(
            "Given the heads of two sorted singly linked lists, merge them into one sorted "
                + "list and return its head. The lists are made of Node objects (int val, Node "
                + "next). Build the result by re-linking the existing nodes.")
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
                "The result is sorted in ascending order.",
                "Reuse the existing nodes; do not create new ones.",
                "Either list (or both) can be empty (null).",
                "Keep duplicates."
            ))
        .examples(
            List.of(
                "Input: 1 -> 2 -> 4 and 1 -> 3 -> 4 → Output: 1 -> 1 -> 2 -> 3 -> 4 -> 4",
                "Input: empty and 0 → Output: 0"
            ))
        .hint(
            "Start from a dummy node and keep a tail pointer. Repeatedly attach the smaller "
                + "of the two front nodes to the tail, then attach whatever is left.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Merge Two Sorted Lists.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .helpers(HarnessSource.LINKED_LIST_HELPERS)
        .helpers("""
            // Merges two fresh lists and checks every result node came from them.
            private static boolean reusesNodes() {
                Node a = list(1, 4);
                Node b = list(2, 3);
                Set<Node> original = new HashSet<>();
                for (Node n = a; n != null; n = n.next) {
                    original.add(n);
                }
                for (Node n = b; n != null; n = n.next) {
                    original.add(n);
                }
                int seen = 0;
                for (Node n = mergeTwoLists(a, b); n != null && seen < 100; n = n.next, seen++) {
                    if (!original.contains(n)) {
                        return false;
                    }
                }
                return seen == 4;
            }
            """)
        .test(
            "basic case",
            "List.of(1, 1, 2, 3, 4, 4)",
            "values(mergeTwoLists(list(1, 2, 4), list(1, 3, 4)))")
        .test(
            "interleaved",
            "List.of(1, 2, 3, 5, 9, 10, 11)",
            "values(mergeTwoLists(list(1, 5, 9), list(2, 3, 10, 11)))")
        .test(
            "first list smaller",
            "List.of(1, 2, 3, 4)",
            "values(mergeTwoLists(list(1, 2), list(3, 4)))")
        .test(
            "negative values and duplicates",
            "List.of(-3, -3, -3, 0, 2)",
            "values(mergeTwoLists(list(-3, -3, 0), list(-3, 2)))")
        .test(
            "first list empty",
            "List.of(0)",
            "values(mergeTwoLists(list(), list(0)))")
        .test(
            "second list empty",
            "List.of(5, 6)",
            "values(mergeTwoLists(list(5, 6), list()))")
        .test(
            "both lists empty",
            "List.of()",
            "values(mergeTwoLists(list(), list()))")
        .test(
            "reuses the existing nodes",
            "true",
            "reusesNodes()")
        .build(solutionCode);
  }
}
