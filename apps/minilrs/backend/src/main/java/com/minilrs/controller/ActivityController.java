package com.minilrs.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.minilrs.service.ActivityService;
import com.minilrs.service.StatementService;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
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
@RequestMapping("/xapi/activities")
public class ActivityController {

  private final ActivityService activityService;
  private final StatementService statementService;

  public ActivityController(ActivityService activityService, StatementService statementService) {
    this.activityService = activityService;
    this.statementService = statementService;
  }

  @GetMapping
  public ResponseEntity<?> getActivity(@RequestParam("activityId") String activityId) {
    return ResponseEntity.ok(activityService.describeActivity(activityId));
  }

  @GetMapping("/state")
  public ResponseEntity<?> getActivityState(
      @RequestParam("activityId") String activityId,
      @RequestParam("agent") String agent,
      @RequestParam(required = false) String stateId,
      @RequestParam(required = false) UUID registration,
      @RequestParam(required = false) String since) {
    String agentMbox = activityService.extractAgentMbox(agent);
    OffsetDateTime sinceDate = statementService.parseDate(since);

    if (stateId == null || stateId.isBlank()) {
      List<String> stateIds = activityService.listStateIds(
          activityId,
          agentMbox,
          registration,
          sinceDate);
      return ResponseEntity.ok(stateIds);
    }

    return activityService.getStateDocument(activityId, agentMbox, stateId, registration)
        .<ResponseEntity<?>>map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
  }

  @PutMapping("/state")
  public ResponseEntity<Void> putActivityState(
      @RequestParam("activityId") String activityId,
      @RequestParam("agent") String agent,
      @RequestParam("stateId") String stateId,
      @RequestParam(required = false) UUID registration,
      @RequestBody JsonNode document) {
    activityService.upsertStateDocument(
        activityId,
        activityService.extractAgentMbox(agent),
        stateId,
        registration,
        document);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/state")
  public ResponseEntity<Void> postActivityState(
      @RequestParam("activityId") String activityId,
      @RequestParam("agent") String agent,
      @RequestParam("stateId") String stateId,
      @RequestParam(required = false) UUID registration,
      @RequestBody JsonNode document) {
    activityService.upsertStateDocument(
        activityId,
        activityService.extractAgentMbox(agent),
        stateId,
        registration,
        document);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/state")
  public ResponseEntity<Void> deleteActivityState(
      @RequestParam("activityId") String activityId,
      @RequestParam("agent") String agent,
      @RequestParam("stateId") String stateId,
      @RequestParam(required = false) UUID registration) {
    activityService.deleteStateDocument(
        activityId,
        activityService.extractAgentMbox(agent),
        stateId,
        registration);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/profile")
  public ResponseEntity<?> getActivityProfile(
      @RequestParam("activityId") String activityId,
      @RequestParam(required = false) String profileId,
      @RequestParam(required = false) String since) {
    if (profileId == null || profileId.isBlank()) {
      return ResponseEntity.ok(activityService.listActivityProfileIds(
          activityId,
          statementService.parseDate(since)));
    }
    return activityService.getActivityProfileDocument(activityId, profileId)
        .<ResponseEntity<?>>map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
  }

  @PutMapping("/profile")
  public ResponseEntity<Void> putActivityProfile(
      @RequestParam("activityId") String activityId,
      @RequestParam("profileId") String profileId,
      @RequestBody JsonNode document) {
    activityService.upsertActivityProfileDocument(activityId, profileId, document);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/profile")
  public ResponseEntity<Void> postActivityProfile(
      @RequestParam("activityId") String activityId,
      @RequestParam("profileId") String profileId,
      @RequestBody JsonNode document) {
    activityService.upsertActivityProfileDocument(activityId, profileId, document);
    return ResponseEntity.noContent().build();
  }

  @DeleteMapping("/profile")
  public ResponseEntity<Void> deleteActivityProfile(
      @RequestParam("activityId") String activityId,
      @RequestParam("profileId") String profileId) {
    activityService.deleteActivityProfileDocument(activityId, profileId);
    return ResponseEntity.noContent().build();
  }
}
