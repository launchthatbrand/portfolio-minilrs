package com.minilrs.controller;

import com.minilrs.service.DashboardService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

  private final DashboardService dashboardService;

  public DashboardController(DashboardService dashboardService) {
    this.dashboardService = dashboardService;
  }

  @GetMapping("/summary")
  public DashboardService.DashboardSummary summary() {
    return dashboardService.summary();
  }

  @GetMapping("/top-verbs")
  public List<DashboardServiceVerbResponse> topVerbs(
      @RequestParam(defaultValue = "7") int limit) {
    int normalizedLimit = Math.max(1, Math.min(25, limit));
    return dashboardService.topVerbs(normalizedLimit).stream()
        .map(item -> new DashboardServiceVerbResponse(item.verb(), item.count()))
        .toList();
  }

  @GetMapping("/statements")
  public List<StatementFeedResponse> statements(
      @RequestParam(defaultValue = "20") int limit,
      @RequestParam(defaultValue = "0") int offset) {
    int normalizedLimit = Math.max(1, Math.min(100, limit));
    int normalizedOffset = Math.max(0, offset);

    return dashboardService.statementFeed(normalizedLimit, normalizedOffset).stream()
        .map(row -> new StatementFeedResponse(
            row.id().toString(),
            row.actor(),
            row.verb(),
            row.objectId(),
            row.stored().toString(),
            row.payload()))
        .toList();
  }

  public record DashboardServiceVerbResponse(
      String verb,
      long count) {}

  public record StatementFeedResponse(
      String id,
      String actor,
      String verb,
      String object,
      String stored,
      Object payload) {}
}
