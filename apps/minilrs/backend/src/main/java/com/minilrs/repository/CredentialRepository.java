package com.minilrs.repository;

import com.minilrs.entity.CredentialEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CredentialRepository extends JpaRepository<CredentialEntity, UUID> {

  Optional<CredentialEntity> findByNameAndRevokedFalse(String name);

  List<CredentialEntity> findAllByRevokedFalseOrderByCreatedAtDesc();
}
