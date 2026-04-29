package com.minilrs.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "lrs_statements")
public class StatementEntity {

  @Id
  private UUID id;

  @Column(name = "actor_mbox")
  private String actorMbox;

  @Column(name = "verb_id", nullable = false)
  private String verbId;

  @Column(name = "object_id", nullable = false)
  private String objectId;

  @Column(nullable = false)
  private OffsetDateTime stored;

  private OffsetDateTime timestamp;

  private UUID registration;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(columnDefinition = "jsonb", nullable = false)
  private JsonNode payload;

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getActorMbox() {
    return actorMbox;
  }

  public void setActorMbox(String actorMbox) {
    this.actorMbox = actorMbox;
  }

  public String getVerbId() {
    return verbId;
  }

  public void setVerbId(String verbId) {
    this.verbId = verbId;
  }

  public String getObjectId() {
    return objectId;
  }

  public void setObjectId(String objectId) {
    this.objectId = objectId;
  }

  public OffsetDateTime getStored() {
    return stored;
  }

  public void setStored(OffsetDateTime stored) {
    this.stored = stored;
  }

  public OffsetDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(OffsetDateTime timestamp) {
    this.timestamp = timestamp;
  }

  public UUID getRegistration() {
    return registration;
  }

  public void setRegistration(UUID registration) {
    this.registration = registration;
  }

  public JsonNode getPayload() {
    return payload;
  }

  public void setPayload(JsonNode payload) {
    this.payload = payload;
  }
}
