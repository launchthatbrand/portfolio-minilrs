package com.minilrs.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.minilrs.service.StatementService;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/xapi/statements")
public class StatementController {

  private final StatementService statementService;

  public StatementController(StatementService statementService) {
    this.statementService = statementService;
  }

  @PostMapping
  public ResponseEntity<List<UUID>> postStatements(@RequestBody JsonNode payload) {
    return ResponseEntity.ok(statementService.store(payload));
  }

  @PutMapping
  public ResponseEntity<Void> putStatement(
      @RequestParam("statementId") UUID statementId,
      @RequestBody JsonNode payload) {
    StatementService.PutStatementResult result = statementService.put(statementId, payload);
    return switch (result) {
      case CREATED -> ResponseEntity.status(HttpStatus.NO_CONTENT).build();
      case IDEMPOTENT -> ResponseEntity.noContent().build();
      case CONFLICT -> ResponseEntity.status(HttpStatus.CONFLICT).build();
    };
  }

  @GetMapping
  public ResponseEntity<?> getStatements(
      @RequestParam(required = false) String agent,
      @RequestParam(required = false) String verb,
      @RequestParam(required = false) String activity,
      @RequestParam(required = false) String since,
      @RequestParam(required = false) String until,
      @RequestParam(required = false) UUID registration,
      @RequestParam(required = false) UUID statementId,
      @RequestParam(required = false) UUID voidedStatementId,
      @RequestParam(defaultValue = "20") Integer limit,
      @RequestParam(defaultValue = "0") Integer offset,
      @RequestParam(defaultValue = "false") boolean ascending) {
    if (statementId != null || voidedStatementId != null) {
      UUID requestedId = statementId != null ? statementId : voidedStatementId;
      return statementService.getById(requestedId)
          .<ResponseEntity<?>>map(ResponseEntity::ok)
          .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    int normalizedLimit = Math.max(1, Math.min(limit, 200));
    int normalizedOffset = Math.max(0, offset);
    OffsetDateTime sinceDate = statementService.parseDate(since);
    OffsetDateTime untilDate = statementService.parseDate(until);

    StatementService.StatementQueryResult result = statementService.query(
        new StatementService.StatementQueryFilters(
            agent,
            statementService.extractAgentMbox(agent),
            verb,
            activity,
            sinceDate,
            untilDate,
            registration,
            normalizedLimit,
            normalizedOffset,
            ascending));

    Map<String, Object> body = new LinkedHashMap<>();
    body.put("statements", result.statements());
    body.put("more", result.more());
    return ResponseEntity.ok(body);
  }
}
