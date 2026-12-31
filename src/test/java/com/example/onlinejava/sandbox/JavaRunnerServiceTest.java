package com.example.onlinejava.sandbox;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.LockSupport;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Unit tests for {@link JavaRunnerService} that need no Docker: what a
 * submission does while it waits for an execution slot.
 */
class JavaRunnerServiceTest {

  @TempDir
  Path sandboxRoot;

  /**
   * Regression test: the temporary directory used to be created before the
   * slot was taken, so a queued submission owned a directory for its whole
   * wait and {@link SandboxReaperService} could delete it mid-run.
   */
  @Test
  void waitingForSlotCreatesNoTemporaryDirectory() throws Exception {
    final Semaphore noFreeSlots = new Semaphore(0);
    final JavaRunnerService service = new JavaRunnerService(sandboxRoot, false, noFreeSlots);
    final AtomicReference<Thread> runner = new AtomicReference<>();

    final CompletableFuture<String> result = CompletableFuture.supplyAsync(() -> {
      runner.set(Thread.currentThread());
      return service.run("public class Main { }");
    });
    waitUntil(noFreeSlots::hasQueuedThreads);

    assertThat(directoriesIn(sandboxRoot)).isZero();

    runner.get().interrupt();
    assertThat(result.get(10, TimeUnit.SECONDS)).isEqualTo("Execution was interrupted.");
    assertThat(directoriesIn(sandboxRoot)).isZero();
    assertThat(noFreeSlots.availablePermits())
        .as("a slot that was never acquired must not be released")
        .isZero();
  }

  @Test
  void reaperThresholdLeavesRoomForFullExecution() {
    final long reaperThreshold = SandboxReaperService.ORPHAN_AGE_THRESHOLD_SECONDS;
    final long longestRun = JavaRunnerService.EXECUTION_TIMEOUT_SECONDS + 30L;

    assertThat(reaperThreshold).isGreaterThan(longestRun);
  }

  private static long directoriesIn(final Path root) throws IOException {
    try (Stream<Path> entries = Files.list(root)) {
      return entries.filter(Files::isDirectory).count();
    }
  }

  private static void waitUntil(final BooleanSupplier condition) {
    final long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
    while (!condition.getAsBoolean()) {
      if (System.nanoTime() > deadline) {
        throw new AssertionError("condition not reached within 10 seconds");
      }
      LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(10));
    }
  }
}
