package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Flood Fill problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class FloodFillProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static int[][] floodFill(int[][] image, int row, int col, int color)";

  /**
   * Returns the Flood Fill problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Flood Fill",
        Topic.GRAPHS, Difficulty.EASY)
        .slug("flood-fill")
        .description(
            "An image is a grid of colour numbers. Starting at pixel (row, col), repaint it "
                + "and every pixel connected to it through up, down, left or right neighbours of "
                + "the same original colour with the new color. Return the image.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "Only 4-directional neighbours are connected (no diagonals).",
                "Only pixels with the starting pixel's original colour change.",
                "If the new colour equals the original, nothing changes.",
                "You can change image in place and return it."
            ))
        .examples(
            List.of(
                "Input: [[1, 1, 1], [1, 1, 0], [1, 0, 1]], row = 1, col = 1, color = 2 → "
                    + "Output: [[2, 2, 2], [2, 2, 0], [2, 0, 1]]",
                "Input: [[0, 0, 0], [0, 0, 0]], row = 0, col = 0, color = 0 → Output: "
                    + "unchanged"
            ))
        .hint(
            "Depth-first search from the start pixel with a stack (or recursion). Skip "
                + "pixels that are outside the grid or not the original colour. Return early if "
                + "the colour doesn't change, or the search never ends.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Flood Fill.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "basic case",
            "new int[][]{{2, 2, 2}, {2, 2, 0}, {2, 0, 1}}",
            "floodFill(new int[][]{{1, 1, 1}, {1, 1, 0}, {1, 0, 1}}, 1, 1, 2)")
        .test(
            "same colour changes nothing",
            "new int[][]{{0, 0, 0}, {0, 0, 0}}",
            "floodFill(new int[][]{{0, 0, 0}, {0, 0, 0}}, 0, 0, 0)")
        .test(
            "diagonals are not connected",
            "new int[][]{{9, 0}, {0, 1}}",
            "floodFill(new int[][]{{1, 0}, {0, 1}}, 0, 0, 9)")
        .test(
            "start in a corner",
            "new int[][]{{4, 4}, {4, 4}}",
            "floodFill(new int[][]{{1, 1}, {1, 1}}, 1, 1, 4)")
        .test(
            "region in the middle",
            "new int[][]{{0, 0, 0}, {0, 7, 0}, {0, 0, 0}}",
            "floodFill(new int[][]{{0, 0, 0}, {0, 1, 0}, {0, 0, 0}}, 1, 1, 7)")
        .test(
            "single pixel",
            "new int[][]{{3}}",
            "floodFill(new int[][]{{5}}, 0, 0, 3)")
        .build(solutionCode);
  }
}
