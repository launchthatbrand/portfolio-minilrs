package com.minilrs.repository;

import com.minilrs.entity.ActivityProfileEntity;
import com.minilrs.entity.ActivityProfileId;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityProfileRepository extends JpaRepository<ActivityProfileEntity, ActivityProfileId> {

  List<ActivityProfileEntity> findByActivityIdOrderByUpdatedAsc(String activityId);

  List<ActivityProfileEntity> findByActivityIdAndUpdatedAfterOrderByUpdatedAsc(
      String activityId,
      OffsetDateTime since);
}
