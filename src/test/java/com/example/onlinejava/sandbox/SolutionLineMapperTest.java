package com.example.onlinejava.sandbox;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.datastructures.ProductExceptSelfProblem;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SolutionLineMapperTest {

  private static final String SOURCE = String.join("\n",
      "import java.util.*;",
      "public class Main {",
      "    public static int f(int x) {",
      "        int y = x;",
      "        return y +;",
      "    }",
      "    static void test() { f(1); }",
      "}");

  private static final String SOLUTION = "        int y = x;\n        return y +;";

  @Test
  void compilerErrorInTheSolutionGetsTheEditorLine() {
    final String output = "Main.java:5: error: illegal start of expression\n1 error";

    assertThat(SolutionLineMapper.remap(output, SOURCE, SOLUTION, "public static int f(int x)"))
        .isEqualTo("line 2: error: illegal start of expression\n1 error");
  }

  @Test
  void stackTraceLinesInTheSolutionAreMappedToo() {
    final String output = "\tat Main.f(Main.java:4)\n\tat Main.test(Main.java:7)";

    assertThat(SolutionLineMapper.remap(output, SOURCE, SOLUTION, "public static int f(int x)"))
        .isEqualTo("\tat Main.f(line 1)\n\tat Main.test(Main.java:7)");
  }

  @Test
  void outputIsUnchangedWhenTheSolutionIsNotInTheSource() {
    final String output = "Main.java:5: error";

    assertThat(SolutionLineMapper.remap(output, SOURCE, "return 42;", null)).isEqualTo(output);
    assertThat(SolutionLineMapper.remap(output, SOURCE, "   ", null)).isEqualTo(output);
  }

  /**
   * The case from the screenshot: a real harness, compiled by the real javac.
   * The broken {@code return} is on editor line 3.
   */
  @Test
  void realHarnessCompileErrorPointsAtTheEditorLine(@TempDir final Path dir) throws Exception {
    final String solution = "// Write your solution here\n{\n    return int [0,1];\n    }";
    final ProblemDefinition problem = new ProductExceptSelfProblem();
    final String source = problem.buildTestSource(solution);
    final Path file = dir.resolve("Main.java");
    Files.writeString(file, source);

    final ByteArrayOutputStream errors = new ByteArrayOutputStream();
    ToolProvider.getSystemJavaCompiler().run(null, null, errors, file.toString());
    final String output = errors.toString(StandardCharsets.UTF_8);

    assertThat(output).doesNotContain("Main.java:3:");
    final String mapped = SolutionLineMapper.remap(output, source, solution,
        problem.getProblem().getMethodSignature());
    assertThat(mapped).contains("line 3: error:").doesNotContain("Main.java:");
  }
}
