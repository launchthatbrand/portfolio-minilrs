package com.minilrs.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minilrs.entity.ActivityProfileEntity;
import com.minilrs.entity.ActivityProfileId;
import com.minilrs.entity.ActivityStateEntity;
import com.minilrs.entity.ActivityStateId;
import com.minilrs.entity.AgentProfileEntity;
import com.minilrs.entity.AgentProfileId;
import com.minilrs.repository.ActivityProfileRepository;
import com.minilrs.repository.ActivityStateRepository;
import com.minilrs.repository.AgentProfileRepository;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ActivityService {

  private static final UUID NIL_UUID = UUID.fromString("00000000-0000-0000-0000-000000000000");

  private final ActivityStateRepository activityStateRepository;
  private final ActivityProfileRepository activityProfileRepository;
  private final AgentProfileRepository agentProfileRepository;
  private final ObjectMapper objectMapper;

  public ActivityService(
      ActivityStateRepository activityStateRepository,
      ActivityProfileRepository activityProfileRepository,
      AgentProfileRepository agentProfileRepository,
      ObjectMapper objectMapper) {
    this.activityStateRepository = activityStateRepository;
    this.activityProfileRepository = activityProfileRepository;
    this.agentProfileRepository = agentProfileRepository;
    this.objectMapper = objectMapper;
  }

  @Transactional(readOnly = true)
  public Map<String, Object> describeActivity(String activityId) {
    Map<String, Object> definition = new LinkedHashMap<>();
    definition.put("id", activityId);
    definition.put("objectType", "Activity");
    return definition;
  }

  @Transactional(readOnly = true)
  public List<String> listStateIds(
      String activityId,
      String agentMbox,
      UUID registration,
      OffsetDateTime since) {
    List<ActivityStateEntity> states = since == null
        ? activityStateRepository.findByActivityIdAndAgentMboxAndRegistration(
            activityId,
            agentMbox,
            normalizeRegistration(registration))
        : activityStateRepository.findByActivityIdAndAgentMboxAndRegistrationAndUpdatedAfterOrderByUpdatedAsc(
            activityId,
            agentMbox,
            normalizeRegistration(registration),
            since);

    return states.stream()
        .map(ActivityStateEntity::getStateId)
        .toList();
  }

  @Transactional(readOnly = true)
  public Optional<JsonNode> getStateDocument(
      String activityId,
      String agentMbox,
      String stateId,
      UUID registration) {
    return activityStateRepository.findById(
            new ActivityStateId(activityId, agentMbox, stateId, normalizeRegistration(registration)))
        .map(ActivityStateEntity::getDocument);
  }

  @Transactional
  public void upsertStateDocument(
      String activityId,
      String agentMbox,
      String stateId,
      UUID registration,
      JsonNode document) {
    ActivityStateEntity entity = activityStateRepository.findById(
            new ActivityStateId(activityId, agentMbox, stateId, normalizeRegistration(registration)))
        .orElseGet(ActivityStateEntity::new);

    entity.setActivityId(activityId);
    entity.setAgentMbox(agentMbox);
    entity.setStateId(stateId);
    entity.setRegistration(normalizeRegistration(registration));
    entity.setDocument(document);
    entity.setUpdated(OffsetDateTime.now());
    activityStateRepository.save(entity);
  }

  @Transactional
  public void deleteStateDocument(
      String activityId,
      String agentMbox,
      String stateId,
      UUID registration) {
    activityStateRepository.deleteById(
        new ActivityStateId(activityId, agentMbox, stateId, normalizeRegistration(registration)));
  }

  @Transactional(readOnly = true)
  public List<String> listActivityProfileIds(String activityId, OffsetDateTime since) {
    List<ActivityProfileEntity> profiles = since == null
        ? activityProfileRepository.findByActivityIdOrderByUpdatedAsc(activityId)
        : activityProfileRepository.findByActivityIdAndUpdatedAfterOrderByUpdatedAsc(activityId, since);
    return profiles.stream()
        .map(ActivityProfileEntity::getProfileId)
        .toList();
  }

  @Transactional(readOnly = true)
  public Optional<JsonNode> getActivityProfileDocument(String activityId, String profileId) {
    return activityProfileRepository.findById(new ActivityProfileId(activityId, profileId))
        .map(ActivityProfileEntity::getDocument);
  }

  @Transactional
  public void upsertActivityProfileDocument(String activityId, String profileId, JsonNode document) {
    ActivityProfileEntity entity = activityProfileRepository.findById(
            new ActivityProfileId(activityId, profileId))
        .orElseGet(ActivityProfileEntity::new);

    entity.setActivityId(activityId);
    entity.setProfileId(profileId);
    entity.setDocument(document);
    entity.setUpdated(OffsetDateTime.now());
    activityProfileRepository.save(entity);
  }

  @Transactional
  public void deleteActivityProfileDocument(String activityId, String profileId) {
    activityProfileRepository.deleteById(new ActivityProfileId(activityId, profileId));
  }

  @Transactional(readOnly = true)
  public Map<String, Object> describeAgent(String agentMbox) {
    Map<String, Object> agent = new LinkedHashMap<>();
    agent.put("objectType", "Agent");
    agent.put("mbox", agentMbox);
    return agent;
  }

  @Transactional(readOnly = true)
  public List<String> listAgentProfileIds(String agentMbox, OffsetDateTime since) {
    List<AgentProfileEntity> profiles = since == null
        ? agentProfileRepository.findByAgentMboxOrderByUpdatedAsc(agentMbox)
        : agentProfileRepository.findByAgentMboxAndUpdatedAfterOrderByUpdatedAsc(agentMbox, since);
    return profiles.stream()
        .map(AgentProfileEntity::getProfileId)
        .toList();
  }

  @Transactional(readOnly = true)
  public Optional<JsonNode> getAgentProfileDocument(String agentMbox, String profileId) {
    return agentProfileRepository.findById(new AgentProfileId(agentMbox, profileId))
        .map(AgentProfileEntity::getDocument);
  }

  @Transactional
  public void upsertAgentProfileDocument(String agentMbox, String profileId, JsonNode document) {
    AgentProfileEntity entity = agentProfileRepository.findById(
            new AgentProfileId(agentMbox, profileId))
        .orElseGet(AgentProfileEntity::new);

    entity.setAgentMbox(agentMbox);
    entity.setProfileId(profileId);
    entity.setDocument(document);
    entity.setUpdated(OffsetDateTime.now());
    agentProfileRepository.save(entity);
  }

  @Transactional
  public void deleteAgentProfileDocument(String agentMbox, String profileId) {
    agentProfileRepository.deleteById(new AgentProfileId(agentMbox, profileId));
  }

  public String extractAgentMbox(String agentParam) {
    if (agentParam == null || agentParam.isBlank()) {
      throw new IllegalArgumentException("agent query parameter is required.");
    }
    try {
      JsonNode parsed = objectMapper.readTree(agentParam);
      String mbox = parsed.path("mbox").asText(null);
      if (mbox == null || mbox.isBlank()) {
        throw new IllegalArgumentException("agent.mbox is required.");
      }
      return mbox;
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid agent parameter.");
    }
  }

  private UUID normalizeRegistration(UUID registration) {
    return registration == null ? NIL_UUID : registration;
  }
}
