package com.example.onlinejava.problem;

import com.example.onlinejava.problem.algorithms.BestTimeToBuySellStockProblem;
import com.example.onlinejava.problem.algorithms.BinarySearchProblem;
import com.example.onlinejava.problem.algorithms.BubbleSortProblem;
import com.example.onlinejava.problem.algorithms.ClimbingStairsProblem;
import com.example.onlinejava.problem.algorithms.CoinChangeProblem;
import com.example.onlinejava.problem.algorithms.CombinationSumProblem;
import com.example.onlinejava.problem.algorithms.ContainerWithMostWaterProblem;
import com.example.onlinejava.problem.algorithms.FirstAndLastPositionProblem;
import com.example.onlinejava.problem.algorithms.GenerateParenthesesProblem;
import com.example.onlinejava.problem.algorithms.HouseRobberProblem;
import com.example.onlinejava.problem.algorithms.InsertionSortProblem;
import com.example.onlinejava.problem.algorithms.IntegerSquareRootProblem;
import com.example.onlinejava.problem.algorithms.JumpGameProblem;
import com.example.onlinejava.problem.algorithms.LongestRepeatingReplacementProblem;
import com.example.onlinejava.problem.algorithms.LongestUniqueSubstringProblem;
import com.example.onlinejava.problem.algorithms.MaxSumSubarrayProblem;
import com.example.onlinejava.problem.algorithms.MergeSortProblem;
import com.example.onlinejava.problem.algorithms.MinimumSizeSubarraySumProblem;
import com.example.onlinejava.problem.algorithms.NonOverlappingIntervalsProblem;
import com.example.onlinejava.problem.algorithms.PermutationsProblem;
import com.example.onlinejava.problem.algorithms.RemoveDuplicatesSortedProblem;
import com.example.onlinejava.problem.algorithms.SearchInsertPositionProblem;
import com.example.onlinejava.problem.algorithms.SortColorsProblem;
import com.example.onlinejava.problem.algorithms.SubsetsProblem;
import com.example.onlinejava.problem.algorithms.ThreeSumProblem;
import com.example.onlinejava.problem.algorithms.TwoSumSortedProblem;
import com.example.onlinejava.problem.datastructures.BinaryTreeMaxDepthProblem;
import com.example.onlinejava.problem.datastructures.ContainsDuplicateProblem;
import com.example.onlinejava.problem.datastructures.CourseScheduleProblem;
import com.example.onlinejava.problem.datastructures.DailyTemperaturesProblem;
import com.example.onlinejava.problem.datastructures.DecodeStringProblem;
import com.example.onlinejava.problem.datastructures.EvaluateRpnProblem;
import com.example.onlinejava.problem.datastructures.FloodFillProblem;
import com.example.onlinejava.problem.datastructures.GroupAnagramsProblem;
import com.example.onlinejava.problem.datastructures.InvertBinaryTreeProblem;
import com.example.onlinejava.problem.datastructures.KthLargestElementProblem;
import com.example.onlinejava.problem.datastructures.LastStoneWeightProblem;
import com.example.onlinejava.problem.datastructures.LevelOrderTraversalProblem;
import com.example.onlinejava.problem.datastructures.LongestCommonPrefixProblem;
import com.example.onlinejava.problem.datastructures.LongestConsecutiveSequenceProblem;
import com.example.onlinejava.problem.datastructures.MaximumSubarrayProblem;
import com.example.onlinejava.problem.datastructures.MergeSortedArraysProblem;
import com.example.onlinejava.problem.datastructures.MergeTwoSortedListsProblem;
import com.example.onlinejava.problem.datastructures.MiddleOfLinkedListProblem;
import com.example.onlinejava.problem.datastructures.MoveZeroesProblem;
import com.example.onlinejava.problem.datastructures.NumberOfIslandsProblem;
import com.example.onlinejava.problem.datastructures.ProductExceptSelfProblem;
import com.example.onlinejava.problem.datastructures.RemoveNthFromEndProblem;
import com.example.onlinejava.problem.datastructures.ReverseLinkedListProblem;
import com.example.onlinejava.problem.datastructures.ReverseWordsProblem;
import com.example.onlinejava.problem.datastructures.RotateArrayProblem;
import com.example.onlinejava.problem.datastructures.ShortestPathInGridProblem;
import com.example.onlinejava.problem.datastructures.TopFrequentElementsProblem;
import com.example.onlinejava.problem.datastructures.TwoSumProblem;
import com.example.onlinejava.problem.datastructures.ValidAnagramProblem;
import com.example.onlinejava.problem.datastructures.ValidPalindromeProblem;
import com.example.onlinejava.problem.datastructures.ValidParenthesesProblem;
import com.example.onlinejava.problem.datastructures.ValidateBstProblem;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Holds every known {@link ProblemDefinition}, indexed by slug, and
 * registers the built-in problems at startup.
 */
@Component
public class ProblemRegistry {

  /**
   * Order problems are listed in within a topic: easiest first, then by title.
   */
  public static final Comparator<Problem> DISPLAY_ORDER = Comparator
      .comparing(Problem::getDifficulty)
      .thenComparing(Problem::getTitle, String.CASE_INSENSITIVE_ORDER);

  private final Map<String, ProblemDefinition> problems = new HashMap<>();

  /**
   * Creates the registry and registers every built-in problem.
   */
  public ProblemRegistry() {
    register(new BubbleSortProblem());
    register(new BinarySearchProblem());
    register(new LongestUniqueSubstringProblem());
    register(new TwoSumProblem());
    register(new MaximumSubarrayProblem());
    register(new NumberOfIslandsProblem());
    register(new ReverseLinkedListProblem());
    register(new ValidPalindromeProblem());
    register(new ValidParenthesesProblem());
    register(new BinaryTreeMaxDepthProblem());
    register(new ContainerWithMostWaterProblem());
    register(new KthLargestElementProblem());
    register(new SubsetsProblem());
    register(new BestTimeToBuySellStockProblem());
    register(new ClimbingStairsProblem());
    register(new CoinChangeProblem());
    register(new CombinationSumProblem());
    register(new FirstAndLastPositionProblem());
    register(new GenerateParenthesesProblem());
    register(new HouseRobberProblem());
    register(new InsertionSortProblem());
    register(new IntegerSquareRootProblem());
    register(new JumpGameProblem());
    register(new LongestRepeatingReplacementProblem());
    register(new MaxSumSubarrayProblem());
    register(new MergeSortProblem());
    register(new MinimumSizeSubarraySumProblem());
    register(new NonOverlappingIntervalsProblem());
    register(new PermutationsProblem());
    register(new RemoveDuplicatesSortedProblem());
    register(new SearchInsertPositionProblem());
    register(new SortColorsProblem());
    register(new ThreeSumProblem());
    register(new TwoSumSortedProblem());
    register(new ContainsDuplicateProblem());
    register(new CourseScheduleProblem());
    register(new DailyTemperaturesProblem());
    register(new DecodeStringProblem());
    register(new EvaluateRpnProblem());
    register(new FloodFillProblem());
    register(new GroupAnagramsProblem());
    register(new InvertBinaryTreeProblem());
    register(new LastStoneWeightProblem());
    register(new LevelOrderTraversalProblem());
    register(new LongestCommonPrefixProblem());
    register(new LongestConsecutiveSequenceProblem());
    register(new MergeSortedArraysProblem());
    register(new MergeTwoSortedListsProblem());
    register(new MiddleOfLinkedListProblem());
    register(new MoveZeroesProblem());
    register(new ProductExceptSelfProblem());
    register(new RemoveNthFromEndProblem());
    register(new ReverseWordsProblem());
    register(new RotateArrayProblem());
    register(new ShortestPathInGridProblem());
    register(new TopFrequentElementsProblem());
    register(new ValidAnagramProblem());
    register(new ValidateBstProblem());
  }

  /**
   * Adds a problem definition to the registry.
   *
   * @param problemDefinition the problem definition to register
   * @throws IllegalStateException if the slug is already registered
   */
  public void register(ProblemDefinition problemDefinition) {
    Problem problem = problemDefinition.getProblem();
    if (problems.putIfAbsent(problem.getSlug(), problemDefinition) != null) {
      throw new IllegalStateException("Duplicate problem slug: " + problem.getSlug());
    }
  }

  /**
   * Finds a problem definition using its slug.
   *
   * @param slug the problem's unique identifier
   * @return the matching problem definition, or {@code null} if none is
   *     registered under that slug
   */
  public ProblemDefinition getProblem(String slug) {
    return problems.get(slug);
  }

  /**
   * Finds a problem's metadata using its slug.
   *
   * @param slug the problem's unique identifier
   * @return the problem, or empty if none is registered under that slug
   */
  public Optional<Problem> findBySlug(String slug) {
    return Optional.ofNullable(problems.get(slug)).map(ProblemDefinition::getProblem);
  }

  /**
   * Returns every topic in menu order with its problems in
   * {@link #DISPLAY_ORDER}. Topics without problems map to an empty list.
   *
   * @return problems grouped by topic
   */
  public Map<Topic, List<Problem>> problemsByTopic() {
    final Map<Topic, List<Problem>> byTopic = new EnumMap<>(Topic.class);
    for (final Topic topic : Topic.values()) {
      byTopic.put(topic, problems.values().stream()
          .map(ProblemDefinition::getProblem)
          .filter(problem -> problem.getTopic() == topic)
          .sorted(DISPLAY_ORDER)
          .toList());
    }
    return byTopic;
  }

  /**
   * Returns every problem in site order: topics in menu order, and within a
   * topic in {@link #DISPLAY_ORDER}. This is the order of the search palette
   * and of the previous/next links on problem pages.
   *
   * @return all problems, flattened in site order
   */
  public List<Problem> problemsInOrder() {
    return problemsByTopic().values().stream()
        .flatMap(List::stream)
        .toList();
  }

  /**
   * Returns all registered problem definitions.
   *
   * @return an immutable snapshot of every registered problem definition
   */
  public List<ProblemDefinition> getAllProblems() {
    return List.copyOf(problems.values());
  }
}
