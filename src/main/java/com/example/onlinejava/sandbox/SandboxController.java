package com.example.onlinejava.sandbox;

import com.example.onlinejava.problem.ProblemDefinition;
import com.example.onlinejava.problem.ProblemRegistry;
import com.example.onlinejava.problem.SolutionCodeGuard;
import com.example.onlinejava.ratelimit.UserRateLimiter;
import com.example.onlinejava.user.AppUserPrincipal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles HTTP requests for executing Java source code.
 *
 * <p>This controller does not run any code itself. Both endpoints hand
 * the source off to {@link SandboxExecutionGateway}, which sends it to
 * RabbitMQ and waits for the result -- see that class for how the
 * actual execution happens.
 *
 * <p>Before that, every run is checked against three limits: the source
 * may be at most {@value #MAX_SOURCE_LENGTH} characters (413 otherwise);
 * each user may start {@link UserRateLimiter.Action#RUN} runs per minute;
 * and each user may have only one run in flight at a time (both 429
 * otherwise). The gateway only caps runs in flight across all users, and
 * a request can hold its gateway slot for up to 90 seconds, so a rate
 * limit alone would still let one account keep every slot busy; the
 * one-at-a-time rule is what stops that.
 */

@RestController
public final class SandboxController {

  /**
   * Longest accepted submission, in characters. Far above any real
   * solution. Spring has already read the body by the time this is checked,
   * so it doesn't save the app's memory; it keeps huge messages out of
   * RabbitMQ and the runner.
   */
  static final int MAX_SOURCE_LENGTH = 64_000;

  /**
   * Ids of users who have a run in flight. In memory, like the rate
   * limiter, which fits the single-instance deployment.
   */
  private final Set<Long> usersRunning = ConcurrentHashMap.newKeySet();

  /**
   * Sends a code submission to RabbitMQ and blocks until the result
   * comes back. This is the only way this controller triggers code
   * execution; it never calls Docker or {@link JavaRunnerService}
   * itself.
   */
  private final SandboxExecutionGateway sandboxExecutionGateway;

  /**
   * Registry containing all available coding problems.
   */
  private final ProblemRegistry problemRegistry;

  /**
   * Per-user budget for code runs.
   */
  private final UserRateLimiter rateLimiter;

  /**
   * Creates a sandbox controller.
   *
   * @param sandboxExecutionGateway used to run submitted code via
   *     RabbitMQ and wait for the result
   * @param registry registry containing available problems
   * @param rateLimiter per-user budget for code runs
   */
  public SandboxController(
      final SandboxExecutionGateway sandboxExecutionGateway,
      final ProblemRegistry registry,
      final UserRateLimiter rateLimiter
  ) {
    this.sandboxExecutionGateway = sandboxExecutionGateway;
    this.problemRegistry = registry;
    this.rateLimiter = rateLimiter;
  }

  /**
   * Executes Java source code submitted as-is from the sandbox page.
   *
   * @param sourceCode complete Java source code
   * @param user the signed-in user, charged one run
   * @return execution output
   */
  @PostMapping(
      value = "/sandbox/run",
      consumes = MediaType.TEXT_PLAIN_VALUE,
      produces = MediaType.TEXT_PLAIN_VALUE
  )
  public String run(
      final @RequestBody String sourceCode,
      @AuthenticationPrincipal final AppUserPrincipal user
  ) {
    checkLimits(sourceCode, user);
    return executeAs(user, sourceCode);
  }

  /**
   * Builds the full test source for a registered problem (the user's
   * solution plus the problem's hidden tests) and executes it.
   *
   * <p>Answers 404 for an unknown slug, 413 and 429 for the limits
   * described on the class, and 400 when
   * {@link SolutionCodeGuard} finds unbalanced braces (which could close
   * the method early and inject code around the hidden tests).
   *
   * @param slug problem slug
   * @param solutionCode solution code submitted by the user
   * @param user the signed-in user, charged one run
   * @return test execution output, with compiler and stack-trace line
   *     numbers in the user's code translated to editor lines
   *     ({@link SolutionLineMapper})
   */
  @PostMapping(
      value = "/problems/{slug}/run",
      consumes = MediaType.TEXT_PLAIN_VALUE,
      produces = MediaType.TEXT_PLAIN_VALUE
  )
  public String runProblem(
      final @PathVariable String slug,
      final @RequestBody String solutionCode,
      @AuthenticationPrincipal final AppUserPrincipal user
  ) {
    final ProblemDefinition problemDefinition =
        problemRegistry.getProblem(slug);

    if (problemDefinition == null) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND,
          "Problem not found"
      );
    }

    checkLimits(solutionCode, user);

    try {
      SolutionCodeGuard.checkBalancedBraces(solutionCode);
    } catch (IllegalArgumentException exception) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          exception.getMessage()
      );
    }

    final String completeSource =
        problemDefinition.buildTestSource(solutionCode);

    // The harness adds lines above the user's code; report errors with the
    // line numbers the user sees in the editor.
    return SolutionLineMapper.remap(executeAs(user, completeSource), completeSource,
        solutionCode, problemDefinition.getProblem().getMethodSignature());
  }

  /**
   * Rejects a missing user and an oversized submission. Runs before the
   * per-user checks in {@link #executeAs}, so a rejected request doesn't
   * use up any of the user's budget.
   */
  private static void checkLimits(final String source, final AppUserPrincipal user) {
    if (user == null) {
      // Security config already requires login; this also covers a
      // principal of an unexpected type.
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in");
    }
    if (source.length() > MAX_SOURCE_LENGTH) {
      throw new ResponseStatusException(HttpStatus.CONTENT_TOO_LARGE,
          "Code is too long (at most " + MAX_SOURCE_LENGTH + " characters)");
    }
  }

  /**
   * Runs the source for the user: refuses a second run while one is still
   * in flight (checked first, so a double-click doesn't cost budget), then
   * charges one run and waits for the result.
   */
  private String executeAs(final AppUserPrincipal user, final String source) {
    final long userId = user.getUserId();
    if (!usersRunning.add(userId)) {
      throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
          "Your previous run is still going. Wait for it to finish.");
    }
    try {
      rateLimiter.check(userId, UserRateLimiter.Action.RUN);
      return sandboxExecutionGateway.execute(source);
    } finally {
      usersRunning.remove(userId);
    }
  }
}
