package com.minilrs.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.minilrs.service.ActivityService;
import com.minilrs.service.StatementService;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/xapi/agents")
public class AgentController {

  private final ActivityService activityService;
  private final StatementService statementService;

  public AgentController(ActivityService activityService, StatementService statementService) {
    this.activityService = activityService;
    this.statementService = statementService;
  }

  @GetMapping
  public ResponseEntity<?> getAgent(@RequestParam("agent") String agent) {
    return ResponseEntity.ok(activityService.describeAgent(activityService.extractAgentMbox(agent)));
  }

  @GetMapping("/profile")
  public ResponseEntity<?> getAgentProfile(
      @RequestParam("agent") String agent,
      @RequestParam(required = false) String profileId,
      @RequestParam(required = false) String since) {
    String agentMbox = activityService.extractAgentMbox(agent);
    OffsetDateTime sinceDate = statementService.parseDate(since);

    if (profileId == null || profileId.isBlank()) {
      return ResponseEntity.ok(activityService.listAgentProfileIds(agentMbox, sinceDate));
    }

    return activityService.getAgentProfileDocument(agentMbox, profileId)
        .<ResponseEntity<?>>map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
  }

  @PutMapping("/profile")
  public ResponseEntity<Void> putAgentProfile(
      @RequestParam("agent") String agent,
      @RequestParam("profileId") String profileId,
      @RequestBody JsonNode document) {
    activityService.upsertAgentProfileDocument(
        activityService.extractAgentMbox(agent),
        profileId,
        document);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/profile")
  public ResponseEntity<Void> postAgentProfile(
      @RequestParam("agent") String agent,
      @RequestParam("profileId") String profileId,
      @RequestBody JsonNode document) {
    activityService.upsertAgentProfileDocument(
        activityService.extractAgentMbox(agent),
        profileId,
        document);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/profile")
  public ResponseEntity<Void> deleteAgentProfile(
      @RequestParam("agent") String agent,
      @RequestParam("profileId") String profileId) {
    activityService.deleteAgentProfileDocument(activityService.extractAgentMbox(agent), profileId);
    return ResponseEntity.noContent().build();
  }
}
