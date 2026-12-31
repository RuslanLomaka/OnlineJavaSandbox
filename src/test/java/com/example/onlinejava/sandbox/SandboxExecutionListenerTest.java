package com.example.onlinejava.sandbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Method;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

/**
 * Unit tests for {@link SandboxExecutionListener}.
 */
class SandboxExecutionListenerTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

  @Test
  void concurrencyMatchesJavaRunnerServicesExecutionSlotLimit() throws NoSuchMethodException {
    final Method method = SandboxExecutionListener.class.getDeclaredMethod(
        "runNextRequestFromQueue", String.class, String.class, Long.class);
    final RabbitListener annotation = method.getAnnotation(RabbitListener.class);

    assertThat(annotation.concurrency())
        .isEqualTo(String.valueOf(JavaRunnerService.MAX_CONCURRENT_EXECUTIONS));
  }

  @Test
  void doesNotLeakTheRawExceptionMessageIntoTheReply() {
    final JavaRunnerService javaRunnerService = mock(JavaRunnerService.class);
    when(javaRunnerService.run("boom")).thenThrow(new RuntimeException(
        "/tmp/online-java-runs/java-sandbox-xyz/Main.java: Permission denied"));
    final SandboxExecutionListener listener =
        new SandboxExecutionListener(javaRunnerService, CLOCK);

    final String result = listener.runNextRequestFromQueue("boom", "test-correlation-id", null);

    assertThat(result)
        .doesNotContain("/tmp/online-java-runs")
        .doesNotContain("Permission denied")
        .isEqualTo("Execution failed due to an internal error. Please try again.");
  }

  @Test
  void skipsRequestWhoseStartDeadlineHasPassed() {
    final JavaRunnerService javaRunnerService = mock(JavaRunnerService.class);
    final SandboxExecutionListener listener =
        new SandboxExecutionListener(javaRunnerService, CLOCK);

    final String result = listener.runNextRequestFromQueue("code", "id", CLOCK.millis() - 1);

    assertThat(result).startsWith("Execution skipped");
    verify(javaRunnerService, never()).run(anyString());
  }

  @Test
  void runsRequestBeforeItsStartDeadline() {
    final JavaRunnerService javaRunnerService = mock(JavaRunnerService.class);
    when(javaRunnerService.run("code")).thenReturn("output");
    final SandboxExecutionListener listener =
        new SandboxExecutionListener(javaRunnerService, CLOCK);

    assertThat(listener.runNextRequestFromQueue("code", "id", CLOCK.millis() + 1_000))
        .isEqualTo("output");
    assertThat(listener.runNextRequestFromQueue("code", "id", null)).isEqualTo("output");
  }
}
