package com.minilrs.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "lrs_activity_state")
@IdClass(ActivityStateId.class)
public class ActivityStateEntity {

  @Id
  @Column(name = "activity_id", nullable = false)
  private String activityId;

  @Id
  @Column(name = "agent_mbox", nullable = false)
  private String agentMbox;

  @Id
  @Column(name = "state_id", nullable = false)
  private String stateId;

  @Id
  @Column(nullable = false)
  private UUID registration;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb", nullable = false)
  private JsonNode document;

  @Column(nullable = false)
  private OffsetDateTime updated;

  public String getActivityId() {
    return activityId;
  }

  public void setActivityId(String activityId) {
    this.activityId = activityId;
  }

  public String getAgentMbox() {
    return agentMbox;
  }

  public void setAgentMbox(String agentMbox) {
    this.agentMbox = agentMbox;
  }

  public String getStateId() {
    return stateId;
  }

  public void setStateId(String stateId) {
    this.stateId = stateId;
  }

  public UUID getRegistration() {
    return registration;
  }

  public void setRegistration(UUID registration) {
    this.registration = registration;
  }

  public JsonNode getDocument() {
    return document;
  }

  public void setDocument(JsonNode document) {
    this.document = document;
  }

  public OffsetDateTime getUpdated() {
    return updated;
  }

  public void setUpdated(OffsetDateTime updated) {
    this.updated = updated;
  }
}
