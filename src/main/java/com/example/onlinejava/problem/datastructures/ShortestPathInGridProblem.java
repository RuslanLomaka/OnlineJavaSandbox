package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Shortest Path in a Grid problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class ShortestPathInGridProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int shortestPath(int[][] grid)";

  /**
   * Returns the Shortest Path in a Grid problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Shortest Path in a Grid",
        Topic.GRAPHS, Difficulty.MEDIUM)
        .slug("shortest-path-in-grid")
        .description(
            "grid has 0 for an open cell and 1 for a wall. Moving one cell up, down, left "
                + "or right at a time, return the fewest steps from the top-left cell to the "
                + "bottom-right cell, or -1 if it cannot be reached.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Moves are up, down, left or right; walls cannot be entered.",
                "Return the number of steps, so a 1 × 1 open grid needs 0.",
                "Return -1 if the target cannot be reached.",
                "Return -1 if the start or the target is a wall."
            ))
        .examples(
            List.of(
                "Input: [[0, 1], [0, 0]] → Output: 2",
                "Input: [[0, 0, 0], [1, 1, 0], [0, 0, 0]] → Output: 4",
                "Input: [[0, 1], [1, 0]] → Output: -1"
            ))
        .hint(
            "Breadth-first search from the start with a queue, storing each cell's distance "
                + "when it is first reached. The first time you reach the target, that distance "
                + "is the answer.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Shortest Path in a Grid.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "small grid",
            "2",
            "shortestPath(new int[][]{{0, 1}, {0, 0}})")
        .test(
            "around a wall",
            "4",
            "shortestPath(new int[][]{{0, 0, 0}, {1, 1, 0}, {0, 0, 0}})")
        .test(
            "winding path",
            "13",
            "shortestPath(new int[][]{{0, 0, 0, 0}, {1, 1, 1, 0}, {0, 0, 0, 0}, {0, 1, 1, "
                + "1}, {0, 0, 0, 0}})")
        .test(
            "blocked",
            "-1",
            "shortestPath(new int[][]{{0, 1}, {1, 0}})")
        .test(
            "start is a wall",
            "-1",
            "shortestPath(new int[][]{{1, 0}, {0, 0}})")
        .test(
            "target is a wall",
            "-1",
            "shortestPath(new int[][]{{0, 0}, {0, 1}})")
        .test(
            "single open cell",
            "0",
            "shortestPath(new int[][]{{0}})")
        .build(solutionCode);
  }
}
