package com.minilrs.repository;

import com.minilrs.entity.ActivityStateEntity;
import com.minilrs.entity.ActivityStateId;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityStateRepository extends JpaRepository<ActivityStateEntity, ActivityStateId> {

  List<ActivityStateEntity> findByActivityIdAndAgentMboxAndRegistration(
      String activityId,
      String agentMbox,
      UUID registration);

  List<ActivityStateEntity> findByActivityIdAndAgentMboxAndRegistrationAndUpdatedAfterOrderByUpdatedAsc(
      String activityId,
      String agentMbox,
      UUID registration,
      OffsetDateTime since);
}
