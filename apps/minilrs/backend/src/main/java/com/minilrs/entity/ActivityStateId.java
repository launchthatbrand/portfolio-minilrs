package com.minilrs.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ActivityStateId implements Serializable {

  private String activityId;
  private String agentMbox;
  private String stateId;
  private UUID registration;

  public ActivityStateId() {}

  public ActivityStateId(String activityId, String agentMbox, String stateId, UUID registration) {
    this.activityId = activityId;
    this.agentMbox = agentMbox;
    this.stateId = stateId;
    this.registration = registration;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    ActivityStateId that = (ActivityStateId) object;
    return Objects.equals(activityId, that.activityId)
        && Objects.equals(agentMbox, that.agentMbox)
        && Objects.equals(stateId, that.stateId)
        && Objects.equals(registration, that.registration);
  }

  @Override
  public int hashCode() {
    return Objects.hash(activityId, agentMbox, stateId, registration);
  }
}
