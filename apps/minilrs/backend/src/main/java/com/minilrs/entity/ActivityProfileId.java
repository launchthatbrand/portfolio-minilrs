package com.minilrs.entity;

import java.io.Serializable;
import java.util.Objects;

public class ActivityProfileId implements Serializable {

  private String activityId;
  private String profileId;

  public ActivityProfileId() {}

  public ActivityProfileId(String activityId, String profileId) {
    this.activityId = activityId;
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
    ActivityProfileId that = (ActivityProfileId) object;
    return Objects.equals(activityId, that.activityId)
        && Objects.equals(profileId, that.profileId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(activityId, profileId);
  }
}
