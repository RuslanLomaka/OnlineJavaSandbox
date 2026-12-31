package com.example.onlinejava.problem.datastructures;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.HarnessSource;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Course Schedule problem:
 * metadata shown on the problem page and the hidden tests used to grade
 * a submitted solution.
 */
@Component
public class CourseScheduleProblem implements ProblemDefinition {

  private static final String SIGNATURE =
      "public static boolean canFinish(int numCourses, int[][] prerequisites)";

  /**
   * Returns the Course Schedule problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder(
        "Course Schedule",
        Topic.GRAPHS, Difficulty.MEDIUM)
        .slug("course-schedule")
        .description(
            "Courses are numbered 0 to numCourses − 1. Each pair [a, b] in prerequisites "
                + "means you must take course b before course a. Return true if it is possible to "
                + "finish every course, which means the prerequisites contain no cycle.")
        .methodSignature(SIGNATURE)
        .starterCode("// Write your solution here")
        .requirements(
            List.of(
                "[a, b] means b must come before a.",
                "Return false if any group of courses depends on itself in a cycle.",
                "A course listed as its own prerequisite is a cycle.",
                "Courses without prerequisites can be taken at any time."
            ))
        .examples(
            List.of(
                "Input: numCourses = 2, prerequisites = [[1, 0]] → Output: true",
                "Input: numCourses = 2, prerequisites = [[1, 0], [0, 1]] → Output: false"
            ))
        .hint(
            "Count each course's prerequisites (its in-degree). Repeatedly take a course "
                + "with no remaining prerequisites and lower the count of the courses that depend "
                + "on it. You can finish if every course gets taken.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a solution to
   * Course Schedule.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return HarnessSource.forMethod(SIGNATURE)
        .test(
            "simple chain",
            "true",
            "canFinish(2, new int[][]{{1, 0}})")
        .test(
            "two-course cycle",
            "false",
            "canFinish(2, new int[][]{{1, 0}, {0, 1}})")
        .test(
            "three-course cycle",
            "false",
            "canFinish(3, new int[][]{{0, 1}, {1, 2}, {2, 0}})")
        .test(
            "longer chain",
            "true",
            "canFinish(4, new int[][]{{1, 0}, {2, 1}, {3, 2}})")
        .test(
            "diamond",
            "true",
            "canFinish(4, new int[][]{{1, 0}, {2, 0}, {3, 1}, {3, 2}})")
        .test(
            "cycle in a separate group",
            "false",
            "canFinish(5, new int[][]{{1, 0}, {3, 4}, {4, 3}})")
        .test(
            "course requires itself",
            "false",
            "canFinish(1, new int[][]{{0, 0}})")
        .test(
            "no prerequisites",
            "true",
            "canFinish(3, new int[][]{})")
        .build(solutionCode);
  }
}
