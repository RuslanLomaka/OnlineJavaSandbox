package com.example.onlinejava.problem.algorithms;

import com.example.onlinejava.problem.Difficulty;
import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.Topic;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Defines the Binary Search problem: metadata shown on the problem page
 * and the test harness used to grade a submitted solution.
 */
@Component
public class BinarySearchProblem implements ProblemDefinition {

  /**
   * Returns the Binary Search problem's metadata and content.
   *
   * @return the problem definition
   */
  @Override
  public Problem getProblem() {
    return new Problem.Builder("Binary Search", Topic.SEARCHING, Difficulty.EASY)
        .slug("binary-search")
        .description("Given a sorted array of integers and a target value, return the index "
            + "of the target. Return -1 if the target is not present.")
        .methodSignature("public static int binarySearch(int[] numbers, int target)")
        .starterCode("// Write your solution here")
        .requirements(List.of(
            "The input array is sorted in ascending order.",
            "Return the index of the target if it exists.",
            "Return -1 if the target is not present.",
            "Do not use a linear search."
        ))
        .examples(List.of(
            "Input: [1, 3, 5, 7, 9], target = 7 → Output: 3",
            "Input: [2, 4, 6, 8, 10], target = 5 → Output: -1",
            "Input: [-5, -2, 0, 3, 8], target = -5 → Output: 0"
        ))
        .hint(
            "Check the middle element and eliminate half of the remaining search space each time.")
        .build();
  }

  /**
   * Builds the complete Java source used to test a Binary Search solution.
   *
   * @param solutionCode the user's submitted method body
   * @return the full {@code Main.java} source, including the test harness
   */
  @Override
  public String buildTestSource(String solutionCode) {
    return """
        public class Main {
        
            public static int binarySearch(
                    int[] numbers,
                    int target
            ) {
        %s
            }
        
            private static int passedTests = 0;
            private static int totalTests = 0;
        
            public static void main(String[] args) {
        
                test(
                        "target in middle",
                        new int[]{1, 3, 5, 7, 9},
                        7,
                        3
                );
        
                test(
                        "target not present",
                        new int[]{2, 4, 6, 8, 10},
                        5,
                        -1
                );
        
                test(
                        "target at beginning",
                        new int[]{-5, -2, 0, 3, 8},
                        -5,
                        0
                );
        
                test(
                        "target at end",
                        new int[]{1, 4, 6, 9, 12},
                        12,
                        4
                );
        
                test(
                        "single element",
                        new int[]{8},
                        8,
                        0
                );

                test("empty array", new int[]{}, 4, -1);
                test("target smaller than every value", new int[]{3, 5, 7}, 1, -1);
                test("target larger than every value", new int[]{1, 3, 5}, 9, -1);
                test("even length, right half", new int[]{2, 4, 6, 8}, 6, 2);
                test("even length, missing in the middle", new int[]{2, 4, 6, 8}, 5, -1);
                test("single element, missing", new int[]{8}, 3, -1);
                performanceTest();
        
                System.out.println();
        
                System.out.println(
                        "Passed "
                                + passedTests
                                + " of "
                                + totalTests
                                + " tests."
                );
        
                if (passedTests == totalTests) {
                    System.out.println("All tests passed!");
                } else {
                    System.exit(1);
                }
            }
        
            // 200,000 lookups in a 200,000-element array: binary search needs
            // about 18 steps each and finishes in milliseconds, while a linear
            // scan needs billions of steps and takes far longer than 2 seconds.
            private static void performanceTest() {
                totalTests++;
                String name = "Large array, many lookups (must not be a linear search)";
                int size = 200_000;
                int[] numbers = new int[size];
                for (int i = 0; i < size; i++) {
                    numbers[i] = i * 2;
                }
                try {
                    long started = System.nanoTime();
                    int wrong = 0;
                    for (int query = 0; query < size; query++) {
                        int target = (int) ((query * 7_919L) %% (size * 2L));
                        int expected = target %% 2 == 0 ? target / 2 : -1;
                        if (binarySearch(numbers, target) != expected) {
                            wrong++;
                        }
                        if (query %% 1_000 == 0
                                && System.nanoTime() - started > 2_000_000_000L) {
                            break;
                        }
                    }
                    long elapsedMillis = (System.nanoTime() - started) / 1_000_000;
                    if (wrong == 0 && elapsedMillis < 2_000) {
                        passedTests++;
                        System.out.println("[PASS] " + name + " (" + elapsedMillis + " ms)");
                    } else {
                        System.out.println("[FAIL] " + name);
                        System.out.println("       Expected: every lookup right, in under 2000 ms");
                        System.out.println("       Actual:   " + wrong + " wrong, in "
                                + elapsedMillis + " ms");
                    }
                } catch (Exception | StackOverflowError exception) {
                    System.out.println("[ERROR] " + name);
                    System.out.println("        " + exception.getClass().getSimpleName()
                            + ": " + exception.getMessage());
                }
            }

            private static void test(
                    String name,
                    int[] numbers,
                    int target,
                    int expected
            ) {
                totalTests++;
        
                try {
                    int actual = binarySearch(numbers, target);
        
                    if (actual == expected) {
                        passedTests++;
                        System.out.println("[PASS] " + name);
                    } else {
                        System.out.println("[FAIL] " + name);
                        System.out.println(
                                "       Expected: " + expected
                        );
                        System.out.println(
                                "       Actual:   " + actual
                        );
                    }
        
                } catch (Exception | StackOverflowError exception) {
                    System.out.println("[ERROR] " + name);
                    System.out.println(
                            "        "
                                    + exception.getClass().getSimpleName()
                                    + ": "
                                    + exception.getMessage()
                    );
                }
            }
        }
        """.formatted(solutionCode);
  }
}