package com.example.onlinejava.sandbox;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Translates line numbers in a problem run's output from the generated
 * {@code Main.java} back to the lines the user sees in the editor.
 *
 * <p>A problem submission is only a method body. The harness puts imports,
 * helpers and the method signature above it, so {@code javac} and stack
 * traces count lines of the whole file: an error on editor line 3 is
 * reported as {@code Main.java:9}. Each {@code Main.java:N} whose line falls
 * inside the user's code becomes {@code line M}, M counted from the first
 * line of the editor. References to lines outside the user's code (the hidden
 * tests) are left as they are.
 */
final class SolutionLineMapper {

  private static final Pattern MAIN_JAVA_LINE = Pattern.compile("Main\\.java:(\\d+)");

  private SolutionLineMapper() {
  }

  /**
   * Rewrites the output's {@code Main.java} line numbers that point into the
   * user's code.
   *
   * @param output the run's output
   * @param completeSource the generated {@code Main.java}
   * @param solutionCode the user's code, spliced verbatim into the source
   * @param methodSignature the method signature the code follows, used to
   *     find the splice point rather than an earlier, accidental match
   * @return the output with editor line numbers, or the output unchanged if
   *     the user's code can't be found in the source
   */
  static String remap(final String output, final String completeSource,
      final String solutionCode, final String methodSignature) {
    if (output == null || solutionCode.isBlank()) {
      return output;
    }
    final int signatureAt = methodSignature == null ? -1 : completeSource.indexOf(methodSignature);
    int start = completeSource.indexOf(solutionCode, Math.max(signatureAt, 0));
    if (start < 0) {
      start = completeSource.indexOf(solutionCode);
    }
    if (start < 0) {
      return output;
    }
    final int firstLine = countNewlines(completeSource, start) + 1;
    final int lastLine = firstLine + countNewlines(solutionCode, solutionCode.length());

    final Matcher matcher = MAIN_JAVA_LINE.matcher(output);
    final StringBuilder result = new StringBuilder();
    while (matcher.find()) {
      final int line = Integer.parseInt(matcher.group(1));
      final String replacement = line >= firstLine && line <= lastLine
          ? "line " + (line - firstLine + 1)
          : matcher.group();
      matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
    }
    matcher.appendTail(result);
    return result.toString();
  }

  private static int countNewlines(final String text, final int end) {
    int count = 0;
    for (int i = 0; i < end; i++) {
      if (text.charAt(i) == '\n') {
        count++;
      }
    }
    return count;
  }
}
