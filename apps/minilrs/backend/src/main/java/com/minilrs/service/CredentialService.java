package com.minilrs.service;

import com.minilrs.entity.CredentialEntity;
import com.minilrs.repository.CredentialRepository;
import jakarta.annotation.PostConstruct;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CredentialService {

  private static final String DEFAULT_ADMIN_SCOPES =
      "statements:read,statements:write,state:read,state:write,profile:read,profile:write,dashboard:read,credentials:read,credentials:write";

  private final CredentialRepository credentialRepository;
  private final PasswordEncoder passwordEncoder;
  private final SecureRandom secureRandom = new SecureRandom();

  @Value("${lrs.bootstrap.admin-name:admin}")
  private String bootstrapAdminName;

  @Value("${lrs.bootstrap.admin-secret:changeme}")
  private String bootstrapAdminSecret;

  public CredentialService(
      CredentialRepository credentialRepository,
      PasswordEncoder passwordEncoder) {
    this.credentialRepository = credentialRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @PostConstruct
  @Transactional
  public void ensureBootstrapCredential() {
    if (credentialRepository.findByNameAndRevokedFalse(bootstrapAdminName).isPresent()) {
      return;
    }

    CredentialEntity entity = new CredentialEntity();
    entity.setId(UUID.randomUUID());
    entity.setName(bootstrapAdminName);
    entity.setSecretHash(passwordEncoder.encode(bootstrapAdminSecret));
    entity.setScopes(DEFAULT_ADMIN_SCOPES);
    entity.setCreatedAt(OffsetDateTime.now());
    entity.setRevoked(false);
    credentialRepository.save(entity);
  }

  @Transactional(readOnly = true)
  public CredentialEntity requireByName(String name) {
    return credentialRepository
        .findByNameAndRevokedFalse(name)
        .orElseThrow(() -> new IllegalArgumentException("Credential not found."));
  }

  @Transactional(readOnly = true)
  public List<CredentialView> listActive() {
    return credentialRepository.findAllByRevokedFalseOrderByCreatedAtDesc().stream()
        .map(this::toView)
        .toList();
  }

  @Transactional
  public CreatedCredentialView create(String name, List<String> scopes) {
    String normalizedName = name == null ? "" : name.trim();
    if (normalizedName.isEmpty()) {
      throw new IllegalArgumentException("Credential name is required.");
    }

    if (credentialRepository.findByNameAndRevokedFalse(normalizedName).isPresent()) {
      throw new IllegalArgumentException("Credential name already exists.");
    }

    List<String> normalizedScopes = normalizeScopes(scopes);
    if (normalizedScopes.isEmpty()) {
      throw new IllegalArgumentException("At least one scope is required.");
    }

    String secret = generateSecret();
    CredentialEntity entity = new CredentialEntity();
    entity.setId(UUID.randomUUID());
    entity.setName(normalizedName);
    entity.setSecretHash(passwordEncoder.encode(secret));
    entity.setScopes(String.join(",", normalizedScopes));
    entity.setCreatedAt(OffsetDateTime.now());
    entity.setRevoked(false);

    CredentialEntity saved = credentialRepository.save(entity);
    return new CreatedCredentialView(
        saved.getId(),
        saved.getName(),
        normalizedScopes,
        saved.getCreatedAt(),
        secret);
  }

  @Transactional
  public void revoke(UUID id) {
    CredentialEntity entity = credentialRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("Credential not found."));
    entity.setRevoked(true);
    credentialRepository.save(entity);
  }

  public boolean matchesSecret(CredentialEntity credential, String rawSecret) {
    return passwordEncoder.matches(rawSecret, credential.getSecretHash());
  }

  public List<String> parseScopes(String scopes) {
    if (scopes == null || scopes.isBlank()) {
      return List.of();
    }
    return List.of(scopes.split(",")).stream()
        .map(String::trim)
        .filter(value -> !value.isBlank())
        .distinct()
        .sorted(Comparator.naturalOrder())
        .collect(Collectors.toList());
  }

  private List<String> normalizeScopes(List<String> scopes) {
    if (scopes == null) {
      return List.of();
    }
    return scopes.stream()
        .map(String::trim)
        .filter(scope -> !scope.isBlank())
        .distinct()
        .sorted(Comparator.naturalOrder())
        .toList();
  }

  private CredentialView toView(CredentialEntity entity) {
    return new CredentialView(
        entity.getId(),
        entity.getName(),
        parseScopes(entity.getScopes()),
        entity.getCreatedAt());
  }

  private String generateSecret() {
    byte[] bytes = new byte[24];
    secureRandom.nextBytes(bytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
  }

  public record CredentialView(
      UUID id,
      String name,
      List<String> scopes,
      OffsetDateTime createdAt) {}

  public record CreatedCredentialView(
      UUID id,
      String name,
      List<String> scopes,
      OffsetDateTime createdAt,
      String secret) {}
}
