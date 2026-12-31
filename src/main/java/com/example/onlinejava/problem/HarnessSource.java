package com.example.onlinejava.problem;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Builds the hidden test harness ({@code Main.java}) for a problem from a
 * method signature and a list of test cases, so a {@link ProblemDefinition}
 * only has to describe what to test.
 *
 * <p>The generated source has the same shape and console output as the
 * hand-written harnesses: the user's method body spliced into the method,
 * one {@code [PASS]}/{@code [FAIL]}/{@code [ERROR]} line per test with
 * {@code Expected:}/{@code Actual:} lines on a failure, a "Passed x of y
 * tests." summary, "All tests passed!" and exit code 0 only when every test
 * passed (the browser console and {@code HarnessVerificationTest} rely on
 * all of that).
 *
 * <p>Values are compared by their printed form ({@code show}), which
 * handles arrays (including nested ones), collections and plain values,
 * so a test is just two Java expressions. {@code anyOrder} and
 * {@code anyOrderDeep} make a comparison ignore the order of a collection's
 * elements (outer level only, or every level).
 *
 * <p>{@link #LINKED_LIST_HELPERS} and {@link #TREE_HELPERS} are the node
 * classes and conversions shared by the linked-list and tree problems.
 */
public final class HarnessSource {

  /** A call to a library sort, see {@link #usesBuiltInSort}. */
  private static final Pattern BUILT_IN_SORT =
      Pattern.compile("\\.\\s*(parallelSort|sort|sorted)\\s*\\(");

  /**
   * The {@code Node} class used by linked-list problems ({@code int val},
   * {@code Node next}), plus {@code list(int...)} to build a list and
   * {@code values(Node)} to read one back as a {@code List<Integer>}.
   * {@code values} stops after 10,000 nodes so a list a solution has
   * accidentally made circular fails a test instead of looping forever.
   */
  public static final String LINKED_LIST_HELPERS = """
      static class Node {
          int val;
          Node next;

          Node(int val) {
              this.val = val;
          }
      }

      private static Node list(int... values) {
          Node dummy = new Node(0);
          Node tail = dummy;
          for (int value : values) {
              tail.next = new Node(value);
              tail = tail.next;
          }
          return dummy.next;
      }

      private static List<Object> values(Node head) {
          List<Object> out = new ArrayList<>();
          for (Node n = head; n != null; n = n.next) {
              if (out.size() == 10_000) {
                  out.add("... (the list loops back on itself)");
                  break;
              }
              out.add(n.val);
          }
          return out;
      }
      """;

  /**
   * The {@code TreeNode} class used by tree problems ({@code int val},
   * {@code TreeNode left, right}), plus {@code tree(Integer...)} to build a
   * tree from level order ({@code null} for a missing child) and
   * {@code levels(TreeNode)} to read one back in the same form, without
   * trailing {@code null}s. {@code levels} stops after 10,000 entries so a
   * tree a solution has accidentally made cyclic fails instead of hanging.
   */
  public static final String TREE_HELPERS = """
      static class TreeNode {
          int val;
          TreeNode left;
          TreeNode right;

          TreeNode(int val) {
              this.val = val;
          }
      }

      private static TreeNode tree(Integer... levelOrder) {
          if (levelOrder.length == 0 || levelOrder[0] == null) {
              return null;
          }
          TreeNode root = new TreeNode(levelOrder[0]);
          Deque<TreeNode> queue = new ArrayDeque<>();
          queue.add(root);
          int i = 1;
          while (!queue.isEmpty() && i < levelOrder.length) {
              TreeNode node = queue.poll();
              if (i < levelOrder.length && levelOrder[i] != null) {
                  node.left = new TreeNode(levelOrder[i]);
                  queue.add(node.left);
              }
              i++;
              if (i < levelOrder.length && levelOrder[i] != null) {
                  node.right = new TreeNode(levelOrder[i]);
                  queue.add(node.right);
              }
              i++;
          }
          return root;
      }

      private static List<Integer> levels(TreeNode root) {
          List<Integer> out = new ArrayList<>();
          if (root == null) {
              return out;
          }
          List<TreeNode> order = new ArrayList<>();
          order.add(root);
          for (int k = 0; k < order.size() && k < 10_000; k++) {
              TreeNode node = order.get(k);
              if (node == null) {
                  out.add(null);
                  continue;
              }
              out.add(node.val);
              order.add(node.left);
              order.add(node.right);
          }
          while (!out.isEmpty() && out.get(out.size() - 1) == null) {
              out.remove(out.size() - 1);
          }
          return out;
      }
      """;

  /**
   * The shared runner: {@code check}, the {@code show} formatter and the
   * {@code anyOrder} helpers, appended to every generated harness.
   */
  private static final String RUNNER = """
          @FunctionalInterface
          private interface Call {
              Object get() throws Exception;
          }

          // Runs one test: compares the printed forms of the two values.
          private static void check(String name, Call expected, Call actual) {
              totalTests++;
              try {
                  String want = show(expected.get());
                  String got = show(actual.get());
                  if (want.equals(got)) {
                      passedTests++;
                      System.out.println("[PASS] " + name);
                  } else {
                      System.out.println("[FAIL] " + name);
                      System.out.println("       Expected: " + want);
                      System.out.println("       Actual:   " + got);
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

          // Prints a value the same way whatever its type.
          private static String show(Object value) {
              if (value == null) {
                  return "null";
              }
              if (value instanceof int[] a) {
                  return Arrays.toString(a);
              }
              if (value instanceof long[] a) {
                  return Arrays.toString(a);
              }
              if (value instanceof double[] a) {
                  return Arrays.toString(a);
              }
              if (value instanceof char[] a) {
                  return Arrays.toString(a);
              }
              if (value instanceof boolean[] a) {
                  return Arrays.toString(a);
              }
              if (value instanceof String s) {
                  return "\\"" + s + "\\"";
              }
              if (value instanceof Object[] a) {
                  return show(Arrays.asList(a));
              }
              if (value instanceof Collection<?> c) {
                  List<String> parts = new ArrayList<>();
                  for (Object element : c) {
                      parts.add(show(element));
                  }
                  return "[" + String.join(", ", parts) + "]";
              }
              return String.valueOf(value);
          }

          // The elements of a collection or array, sorted by printed form,
          // so a test can accept them in any order (outer level only).
          private static List<String> anyOrder(Object value) {
              List<String> parts = new ArrayList<>();
              if (value instanceof Collection<?> c) {
                  for (Object element : c) {
                      parts.add(show(element));
                  }
              } else if (value instanceof Object[] a) {
                  for (Object element : a) {
                      parts.add(show(element));
                  }
              } else if (value instanceof int[] a) {
                  for (int element : a) {
                      parts.add(String.valueOf(element));
                  }
              } else {
                  return value == null ? null : List.of(show(value));
              }
              Collections.sort(parts);
              return parts;
          }

          // Like anyOrder, but the order inside nested collections is
          // ignored too (for groups whose members can come in any order).
          private static List<String> anyOrderDeep(Object value) {
              if (value == null) {
                  return null;
              }
              List<Object> elements = new ArrayList<>();
              if (value instanceof Collection<?> c) {
                  elements.addAll(c);
              } else if (value instanceof Object[] a) {
                  elements.addAll(Arrays.asList(a));
              } else if (value instanceof int[] a) {
                  for (int element : a) {
                      elements.add(element);
                  }
              } else {
                  return List.of(show(value));
              }
              List<String> parts = new ArrayList<>();
              for (Object element : elements) {
                  boolean nested = element instanceof Collection<?>
                          || element instanceof Object[]
                          || element instanceof int[];
                  parts.add(nested ? show(anyOrderDeep(element)) : show(element));
              }
              Collections.sort(parts);
              return parts;
          }
      """;

  private HarnessSource() {
  }

  /**
   * Starts a harness for the method the user implements.
   *
   * @param methodSignature the method's declaration without a body, e.g.
   *     {@code "public static int[] twoSum(int[] numbers, int target)"}
   * @return a builder to add helpers and tests to
   */
  public static Builder forMethod(final String methodSignature) {
    return new Builder(methodSignature);
  }

  /**
   * Reports whether code calls a built-in sort ({@code Arrays.sort},
   * {@code Collections.sort}, {@code List.sort}, {@code parallelSort} or a
   * stream's {@code sorted()}), for sorting problems that ask for an
   * algorithm to be written by hand. Comments are ignored so that a note
   * such as "do not use Arrays.sort" does not count.
   *
   * @param solutionCode the user's submitted method body
   * @return true if the code, without comments, calls a built-in sort
   */
  public static boolean usesBuiltInSort(final String solutionCode) {
    final String withoutComments = solutionCode
        .replaceAll("(?s)/\\*.*?\\*/", " ")
        .replaceAll("//[^\\n]*", " ");
    return BUILT_IN_SORT.matcher(withoutComments).find();
  }

  /**
   * Collects the parts of one harness. Every method returns the builder,
   * so a problem's {@code buildTestSource} reads as one expression.
   */
  public static final class Builder {

    private final String methodSignature;

    private final StringBuilder helpers = new StringBuilder();

    private final List<String> testLines = new ArrayList<>();

    private String forbiddenSortTest;

    private String forbiddenSortAdvice;

    private Builder(final String methodSignature) {
      this.methodSignature = methodSignature;
    }

    /**
     * Adds Java members (classes, fields, methods) to the {@code Main}
     * class, e.g. {@link #LINKED_LIST_HELPERS} or a test-only helper.
     *
     * @param javaCode member declarations
     * @return this builder
     */
    public Builder helpers(final String javaCode) {
      helpers.append(javaCode.stripTrailing()).append("\n\n");
      return this;
    }

    /**
     * Adds a test that passes when both expressions print the same.
     *
     * @param name the test name shown in the console
     * @param expected Java expression for the expected value
     * @param actual Java expression that calls the user's method
     * @return this builder
     */
    public Builder test(final String name, final String expected, final String actual) {
      testLines.add("check(" + javaString(name) + ", () -> " + expected + ", () -> "
          + actual + ");");
      return this;
    }

    /**
     * Adds a test that accepts the elements of the result in any order
     * (the order inside each element still counts).
     *
     * @param name the test name shown in the console
     * @param expected Java expression for the expected collection or array
     * @param actual Java expression that calls the user's method
     * @return this builder
     */
    public Builder testAnyOrder(final String name, final String expected, final String actual) {
      return test(name, "anyOrder(" + expected + ")", "anyOrder(" + actual + ")");
    }

    /**
     * Adds a test that ignores order at every level of a nested result,
     * e.g. groups of words where both the groups and their members can
     * come in any order.
     *
     * @param name the test name shown in the console
     * @param expected Java expression for the expected nested collection
     * @param actual Java expression that calls the user's method
     * @return this builder
     */
    public Builder testAnyOrderDeep(
        final String name,
        final String expected,
        final String actual
    ) {
      return test(name, "anyOrderDeep(" + expected + ")", "anyOrderDeep(" + actual + ")");
    }

    /**
     * Adds a first test that fails when the solution calls a built-in sort
     * (see {@link HarnessSource#usesBuiltInSort}).
     *
     * @param name the test name shown in the console
     * @param advice the line shown under a failure, saying what to do instead
     * @return this builder
     */
    public Builder forbidBuiltInSort(final String name, final String advice) {
      this.forbiddenSortTest = name;
      this.forbiddenSortAdvice = advice;
      return this;
    }

    /**
     * Builds the complete {@code Main.java} with the solution spliced in.
     *
     * @param solutionCode the user's submitted method body
     * @return the full source, ready to compile and run
     */
    public String build(final String solutionCode) {
      final StringBuilder main = new StringBuilder();
      if (forbiddenSortTest != null) {
        final boolean usesSort = usesBuiltInSort(solutionCode);
        main.append("        totalTests++;\n")
            .append("        if (").append(usesSort).append(") {\n")
            .append("            System.out.println(\"[FAIL] \" + ")
            .append(javaString(forbiddenSortTest)).append(");\n")
            .append("            System.out.println(\"       \" + ")
            .append(javaString(forbiddenSortAdvice)).append(");\n")
            .append("        } else {\n")
            .append("            passedTests++;\n")
            .append("            System.out.println(\"[PASS] \" + ")
            .append(javaString(forbiddenSortTest)).append(");\n")
            .append("        }\n");
      }
      for (final String line : testLines) {
        main.append("        ").append(line).append('\n');
      }

      return "import java.util.*;\n"
          + "import java.util.function.*;\n"
          + "\n"
          + "public class Main {\n"
          + "\n"
          + indent(helpers.toString())
          + "    " + methodSignature + " {\n"
          + solutionCode + "\n"
          + "    }\n"
          + "\n"
          + "    private static int passedTests = 0;\n"
          + "    private static int totalTests = 0;\n"
          + "\n"
          + "    public static void main(String[] args) {\n"
          + main
          + "\n"
          + "        System.out.println();\n"
          + "        System.out.println(\"Passed \" + passedTests + \" of \" + totalTests"
          + " + \" tests.\");\n"
          + "        if (passedTests == totalTests) {\n"
          + "            System.out.println(\"All tests passed!\");\n"
          + "        } else {\n"
          + "            System.exit(1);\n"
          + "        }\n"
          + "    }\n"
          + "\n"
          + RUNNER
          + "}\n";
    }

    private static String indent(final String code) {
      if (code.isEmpty()) {
        return "";
      }
      final StringBuilder out = new StringBuilder();
      for (final String line : code.split("\n", -1)) {
        out.append(line.isEmpty() ? "" : "    " + line).append('\n');
      }
      return out.toString();
    }

    private static String javaString(final String text) {
      return "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
  }
}
