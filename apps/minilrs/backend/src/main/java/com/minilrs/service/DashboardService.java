package com.minilrs.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

  private final StatementService statementService;

  public DashboardService(StatementService statementService) {
    this.statementService = statementService;
  }

  @Transactional(readOnly = true)
  public DashboardSummary summary() {
    long totalStatements = statementService.totalStatements();
    long uniqueLearners = statementService.uniqueLearners();
    long completionCount = statementService.completedStatements();
    double completionRate = totalStatements == 0
        ? 0D
        : (double) completionCount / (double) totalStatements;

    return new DashboardSummary(totalStatements, uniqueLearners, completionRate);
  }

  @Transactional(readOnly = true)
  public List<StatementService.VerbBucket> topVerbs(int limit) {
    return statementService.topVerbs(limit);
  }

  @Transactional(readOnly = true)
  public List<StatementService.StatementFeedRow> statementFeed(int limit, int offset) {
    return statementService.feed(limit, offset);
  }

  public record DashboardSummary(
      long totalStatements,
      long uniqueLearners,
      double completionRate) {}
}
