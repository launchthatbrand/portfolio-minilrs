package com.minilrs.repository;

import com.minilrs.entity.StatementEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatementRepository extends JpaRepository<StatementEntity, UUID> {}
