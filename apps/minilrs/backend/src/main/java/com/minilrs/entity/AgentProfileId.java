package com.minilrs.entity;

import java.io.Serializable;
import java.util.Objects;

public class AgentProfileId implements Serializable {

  private String agentMbox;
  private String profileId;

  public AgentProfileId() {}

  public AgentProfileId(String agentMbox, String profileId) {
    this.agentMbox = agentMbox;
    this.profileId = profileId;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }
    if (object == null || getClass() != object.getClass()) {
      return false;
    }
    AgentProfileId that = (AgentProfileId) object;
    return Objects.equals(agentMbox, that.agentMbox)
        && Objects.equals(profileId, that.profileId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(agentMbox, profileId);
  }
}
