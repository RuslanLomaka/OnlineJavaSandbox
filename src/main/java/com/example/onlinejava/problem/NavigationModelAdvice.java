package com.example.onlinejava.problem;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Supplies the navbar's search palette (Ctrl/Cmd+K or {@code /},
 * {@code /js/nav.js}) with every topic, grouped by section, as the
 * {@code navSections} model attribute, and with every problem as
 * {@code navProblems}.
 *
 * <p>Problems are registered at startup and never change, so both lists are
 * built once and reused.
 */
@ControllerAdvice(annotations = Controller.class)
public class NavigationModelAdvice {

  /**
   * One section of topics (Data Structures or Algorithms).
   *
   * @param title section title
   * @param topics topics in display order
   */
  public record NavSection(String title, List<NavTopic> topics) {
  }

  /**
   * One topic entry.
   *
   * @param title topic title
   * @param path topic page URL
   * @param problemCount number of problems in the topic
   */
  public record NavTopic(String title, String path, int problemCount) {
  }

  /**
   * One search-palette entry.
   *
   * @param title problem title
   * @param path problem page URL
   * @param topic topic title, shown next to the title and searched too
   * @param difficulty difficulty label, shown as a chip
   */
  public record NavProblem(String title, String path, String topic, String difficulty) {
  }

  private final List<NavSection> sections;
  private final List<NavProblem> problems;

  /**
   * Builds the palette model.
   *
   * @param registry problem registry; absent in web-layer test slices that
   *     don't load it, in which case the palette is empty
   */
  public NavigationModelAdvice(final ObjectProvider<ProblemRegistry> registry) {
    final ProblemRegistry available = registry.getIfAvailable();
    this.sections = available == null ? List.of() : build(available.problemsByTopic());
    this.problems = available == null ? List.of() : available.problemsInOrder().stream()
        .map(problem -> new NavProblem(problem.getTitle(), problem.getPath(),
            problem.getTopic().title(), problem.getDifficulty().name()))
        .toList();
  }

  /**
   * Returns every problem for the search palette.
   *
   * @return problems in site order
   */
  @ModelAttribute("navProblems")
  public List<NavProblem> navProblems() {
    return problems;
  }

  /**
   * Returns the topics grouped by section, for the search palette.
   *
   * @return sections in display order
   */
  @ModelAttribute("navSections")
  public List<NavSection> navSections() {
    return sections;
  }

  private static List<NavSection> build(final Map<Topic, List<Problem>> byTopic) {
    return Arrays.stream(Topic.Section.values())
        .map(section -> new NavSection(section.title(), Topic.inSection(section).stream()
            .map(topic -> new NavTopic(topic.title(), topic.path(), byTopic.get(topic).size()))
            .toList()))
        .toList();
  }
}
