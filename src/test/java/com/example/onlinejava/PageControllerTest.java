package com.example.onlinejava;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.example.onlinejava.problem.Problem;
import com.example.onlinejava.problem.ProblemRegistry;
import com.example.onlinejava.problem.Topic;
import com.example.onlinejava.security.DevSecurityConfig;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web-layer tests for {@link PageController}: overview, topic pages, problem
 * pages (with their Theory tab and previous/next links), the navbar's
 * search palette, and permanent redirects from the old category URLs.
 */
@WebMvcTest(PageController.class)
@Import({ProblemRegistry.class, DevSecurityConfig.class})
@ActiveProfiles("dev")
class PageControllerTest {

  @Autowired
  private MockMvc mockMvc;

  // A spy on the real registry: it behaves normally, and one test stubs it
  // to have an empty topic (every real topic has problems).
  @MockitoSpyBean
  private ProblemRegistry registry;

  @Test
  void rendersProblemAtCanonicalUrl() throws Exception {
    mockMvc.perform(get("/problems/sorting/bubble-sort"))
        .andExpect(status().isOk())
        .andExpect(view().name("problem"))
        .andExpect(model().attributeExists("problem"));
  }

  @Test
  void oldCategoryUrlsRedirectPermanentlyToCanonicalUrl() throws Exception {
    mockMvc.perform(get("/problems/arrays/bubble-sort"))
        .andExpect(status().isMovedPermanently())
        .andExpect(redirectedUrl("/problems/sorting/bubble-sort"));
    mockMvc.perform(get("/problems/collections/longest-unique-substring"))
        .andExpect(status().isMovedPermanently())
        .andExpect(redirectedUrl("/problems/sliding-window/longest-unique-substring"));
  }

  @Test
  void unknownProblemIs404() throws Exception {
    mockMvc.perform(get("/problems/sorting/does-not-exist"))
        .andExpect(status().isNotFound());
  }

  @Test
  void overviewShowsBothSectionsAsTopicTiles() throws Exception {
    mockMvc.perform(get("/problems"))
        .andExpect(status().isOk())
        .andExpect(view().name("problems"))
        .andExpect(content().string(containsString("Data Structures")))
        .andExpect(content().string(containsString("Algorithms")))
        .andExpect(content().string(containsString("href=\"/problems/sorting\"")))
        .andExpect(content().string(containsString("4 problems")));
  }

  @Test
  void topicPageListsItsProblems() throws Exception {
    mockMvc.perform(get("/problems/sliding-window"))
        .andExpect(status().isOk())
        .andExpect(view().name("topic"))
        .andExpect(content().string(containsString("Longest Substring")));
  }

  @Test
  void emptyTopicPageSaysComingSoon() throws Exception {
    // Every real topic has problems, so pretend Greedy has none.
    final Map<Topic, List<Problem>> byTopic = new EnumMap<>(registry.problemsByTopic());
    byTopic.put(Topic.GREEDY, List.of());
    doReturn(byTopic).when(registry).problemsByTopic();

    mockMvc.perform(get(Topic.GREEDY.path()))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Coming soon")));
  }

  @Test
  void oldSectionPagesRedirectToOverview() throws Exception {
    mockMvc.perform(get("/problems/collections"))
        .andExpect(status().isMovedPermanently())
        .andExpect(redirectedUrl("/problems"));
    mockMvc.perform(get("/problems/algorithms"))
        .andExpect(status().isMovedPermanently())
        .andExpect(redirectedUrl("/problems"));
  }

  @Test
  void unknownTopicIs404() throws Exception {
    mockMvc.perform(get("/problems/no-such-topic"))
        .andExpect(status().isNotFound());
  }

  /**
   * Renders every problem page through Thymeleaf, including its Theory
   * fragment. A template error there fails mid-response, after the 200 is
   * sent, so the test checks that the page got all the way to the end.
   */
  @Test
  void everyProblemPageRendersCompletelyWithItsTheory() throws Exception {
    for (final Problem problem : registry.problemsInOrder()) {
      mockMvc.perform(get(problem.getPath()))
          .andExpect(status().isOk())
          .andExpect(content().string(containsString("id=\"panelTheory\"")))
          .andExpect(content().string(containsString(
              "data-viz=\"" + problem.getSlug() + "\"")))
          .andExpect(content().string(containsString("</html>")));
    }
  }

  @Test
  void problemPageLinksToPreviousAndNextProblem() throws Exception {
    final List<Problem> ordered = registry.problemsInOrder();
    final Problem second = ordered.get(1);
    mockMvc.perform(get(second.getPath()))
        .andExpect(content().string(containsString(
            "href=\"" + ordered.get(0).getPath() + "\"")))
        .andExpect(content().string(containsString(
            "href=\"" + ordered.get(2).getPath() + "\"")))
        .andExpect(content().string(containsString("rel=\"prev\"")))
        .andExpect(content().string(containsString("rel=\"next\"")));
    // The first problem has no previous one.
    mockMvc.perform(get(ordered.get(0).getPath()))
        .andExpect(model().attribute("previousProblem", nullValue()));
  }

  @Test
  void navbarPaletteListsEveryProblem() throws Exception {
    final var result = mockMvc.perform(get("/sandbox"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("id=\"palette\"")));
    for (final Problem problem : registry.problemsInOrder()) {
      result.andExpect(content().string(containsString("href=\"" + problem.getPath() + "\"")));
    }
  }

  @Test
  void navbarShowsBothMenusOnEveryPage() throws Exception {
    mockMvc.perform(get("/sandbox"))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString("Data Structures")))
        .andExpect(content().string(containsString("href=\"/problems/hash-maps-and-sets\"")));
  }
}
