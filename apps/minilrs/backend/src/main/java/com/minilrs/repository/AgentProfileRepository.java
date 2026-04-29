package com.minilrs.repository;

import com.minilrs.entity.AgentProfileEntity;
import com.minilrs.entity.AgentProfileId;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgentProfileRepository extends JpaRepository<AgentProfileEntity, AgentProfileId> {

  List<AgentProfileEntity> findByAgentMboxOrderByUpdatedAsc(String agentMbox);

  List<AgentProfileEntity> findByAgentMboxAndUpdatedAfterOrderByUpdatedAsc(
      String agentMbox,
      OffsetDateTime since);
}
