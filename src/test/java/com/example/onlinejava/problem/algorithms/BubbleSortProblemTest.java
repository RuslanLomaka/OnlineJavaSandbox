package com.example.onlinejava.problem.algorithms;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class BubbleSortProblemTest {

  @ParameterizedTest
  @ValueSource(strings = {
      "java.util.Arrays.sort(numbers);",
      "Arrays.parallelSort(numbers);",
      "java.util.Collections.sort(list);",
      "list.sort(null);",
      "int[] s = Arrays.stream(numbers).sorted().toArray();",
      "Arrays . sort ( numbers );"
  })
  void detectsBuiltInSortCalls(final String code) {
    assertThat(BubbleSortProblem.usesBuiltInSort(code)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(strings = {
      "// do not call Arrays.sort(numbers) here\nint t = numbers[0];",
      "/* numbers.sort() would be cheating */ int t = numbers[0];",
      "for (int i = 0; i < numbers.length; i++) { swapIfNeeded(numbers, i); }",
      "int sorted = 0; boolean sortedFlag = true;"
  })
  void ignoresCommentsAndOrdinaryCode(final String code) {
    assertThat(BubbleSortProblem.usesBuiltInSort(code)).isFalse();
  }
}
