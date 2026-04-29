package com.minilrs.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "lrs_activity_profile")
@IdClass(ActivityProfileId.class)
public class ActivityProfileEntity {

  @Id
  @Column(name = "activity_id", nullable = false)
  private String activityId;

  @Id
  @Column(name = "profile_id", nullable = false)
  private String profileId;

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

  public String getProfileId() {
    return profileId;
  }

  public void setProfileId(String profileId) {
    this.profileId = profileId;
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
