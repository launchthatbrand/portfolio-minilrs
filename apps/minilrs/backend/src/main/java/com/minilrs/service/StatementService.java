package com.minilrs.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minilrs.entity.StatementEntity;
import com.minilrs.repository.StatementRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StatementService {

  private final StatementRepository statementRepository;
  private final EntityManager entityManager;
  private final ObjectMapper objectMapper;

  public StatementService(
      StatementRepository statementRepository,
      EntityManager entityManager,
      ObjectMapper objectMapper) {
    this.statementRepository = statementRepository;
    this.entityManager = entityManager;
    this.objectMapper = objectMapper;
  }

  @Transactional
  public List<UUID> store(JsonNode payload) {
    List<ObjectNode> statements = normalizeStatements(payload);
    List<UUID> ids = new ArrayList<>();

    for (ObjectNode statementNode : statements) {
      UUID statementId = parseOrCreateId(statementNode.path("id").asText(null));
      statementNode.put("id", statementId.toString());
      if (!statementNode.hasNonNull("stored")) {
        statementNode.put("stored", OffsetDateTime.now().toString());
      }

      Optional<StatementEntity> existing = statementRepository.findById(statementId);
      if (existing.isPresent()) {
        if (!existing.get().getPayload().equals(statementNode)) {
          throw new IllegalStateException("Statement conflict for existing id.");
        }
      } else {
        statementRepository.save(toEntity(statementId, statementNode));
      }

      ids.add(statementId);
    }

    return ids;
  }

  @Transactional
  public PutStatementResult put(UUID statementId, JsonNode payload) {
    ObjectNode normalized = normalizeSingleStatement(payload);
    UUID bodyId = parseOrCreateId(normalized.path("id").asText(statementId.toString()));
    if (!statementId.equals(bodyId)) {
      throw new IllegalArgumentException("statementId query parameter does not match payload id.");
    }

    normalized.put("id", statementId.toString());
    if (!normalized.hasNonNull("stored")) {
      normalized.put("stored", OffsetDateTime.now().toString());
    }

    Optional<StatementEntity> existing = statementRepository.findById(statementId);
    if (existing.isPresent()) {
      if (existing.get().getPayload().equals(normalized)) {
        return PutStatementResult.IDEMPOTENT;
      }
      return PutStatementResult.CONFLICT;
    }

    statementRepository.save(toEntity(statementId, normalized));
    return PutStatementResult.CREATED;
  }

  @Transactional(readOnly = true)
  public Optional<JsonNode> getById(UUID statementId) {
    return statementRepository.findById(statementId).map(StatementEntity::getPayload);
  }

  @Transactional(readOnly = true)
  public StatementQueryResult query(StatementQueryFilters filters) {
    StringBuilder sql = new StringBuilder("SELECT * FROM lrs_statements WHERE 1=1");
    Map<String, Object> params = new LinkedHashMap<>();

    if (filters.agentMbox() != null) {
      sql.append(" AND actor_mbox = :actorMbox");
      params.put("actorMbox", filters.agentMbox());
    }
    if (filters.verb() != null) {
      sql.append(" AND verb_id = :verbId");
      params.put("verbId", filters.verb());
    }
    if (filters.activity() != null) {
      sql.append(" AND object_id = :objectId");
      params.put("objectId", filters.activity());
    }
    if (filters.registration() != null) {
      sql.append(" AND registration = :registration");
      params.put("registration", filters.registration());
    }
    if (filters.since() != null) {
      sql.append(" AND stored >= :since");
      params.put("since", filters.since());
    }
    if (filters.until() != null) {
      sql.append(" AND stored <= :until");
      params.put("until", filters.until());
    }

    sql.append(filters.ascending() ? " ORDER BY stored ASC" : " ORDER BY stored DESC");
    sql.append(" LIMIT :limit OFFSET :offset");
    params.put("limit", filters.limit());
    params.put("offset", filters.offset());

    Query query = entityManager.createNativeQuery(sql.toString(), StatementEntity.class);
    params.forEach(query::setParameter);
    @SuppressWarnings("unchecked")
    List<StatementEntity> rows = query.getResultList();

    List<JsonNode> statements = rows.stream().map(StatementEntity::getPayload).toList();
    String more = rows.size() == filters.limit() ? buildMore(filters) : "";
    return new StatementQueryResult(statements, more);
  }

  @Transactional(readOnly = true)
  public long totalStatements() {
    return (long) entityManager.createNativeQuery("SELECT COUNT(*) FROM lrs_statements")
        .getSingleResult();
  }

  @Transactional(readOnly = true)
  public long uniqueLearners() {
    return (long) entityManager.createNativeQuery(
            "SELECT COUNT(DISTINCT actor_mbox) FROM lrs_statements WHERE actor_mbox IS NOT NULL")
        .getSingleResult();
  }

  @Transactional(readOnly = true)
  public long completedStatements() {
    return (long) entityManager.createNativeQuery(
            "SELECT COUNT(*) FROM lrs_statements WHERE verb_id ILIKE '%completed%' OR verb_id ILIKE '%passed%'")
        .getSingleResult();
  }

  @Transactional(readOnly = true)
  public List<VerbBucket> topVerbs(int limit) {
    Query query = entityManager.createNativeQuery(
        "SELECT verb_id, COUNT(*) AS count FROM lrs_statements GROUP BY verb_id ORDER BY count DESC LIMIT :limit");
    query.setParameter("limit", limit);
    @SuppressWarnings("unchecked")
    List<Object[]> rows = query.getResultList();
    return rows.stream()
        .map(row -> new VerbBucket((String) row[0], ((Number) row[1]).longValue()))
        .toList();
  }

  @Transactional(readOnly = true)
  public List<StatementFeedRow> feed(int limit, int offset) {
    Query query = entityManager.createNativeQuery(
        "SELECT * FROM lrs_statements ORDER BY stored DESC LIMIT :limit OFFSET :offset",
        StatementEntity.class);
    query.setParameter("limit", limit);
    query.setParameter("offset", offset);
    @SuppressWarnings("unchecked")
    List<StatementEntity> rows = query.getResultList();
    return rows.stream()
        .map(row -> new StatementFeedRow(
            row.getId(),
            row.getActorMbox() == null ? "unknown" : row.getActorMbox(),
            row.getVerbId(),
            row.getObjectId(),
            row.getStored(),
            objectMapper.convertValue(row.getPayload(), Map.class)))
        .toList();
  }

  public String extractAgentMbox(String agentParam) {
    if (agentParam == null || agentParam.isBlank()) {
      return null;
    }
    try {
      JsonNode parsed = objectMapper.readTree(agentParam);
      return parsed.path("mbox").asText(null);
    } catch (Exception exception) {
      throw new IllegalArgumentException("Invalid agent filter JSON.");
    }
  }

  public OffsetDateTime parseDate(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return OffsetDateTime.parse(raw);
    } catch (DateTimeParseException exception) {
      throw new IllegalArgumentException("Invalid ISO date value.");
    }
  }

  private StatementEntity toEntity(UUID statementId, ObjectNode statementNode) {
    StatementEntity entity = new StatementEntity();
    entity.setId(statementId);
    entity.setActorMbox(extractActor(statementNode));
    entity.setVerbId(statementNode.path("verb").path("id").asText("unknown"));
    entity.setObjectId(statementNode.path("object").path("id").asText("unknown"));
    entity.setStored(OffsetDateTime.now());
    entity.setTimestamp(parseDate(statementNode.path("timestamp").asText(null)));
    entity.setRegistration(parseRegistration(statementNode));
    entity.setPayload(statementNode);
    return entity;
  }

  private UUID parseRegistration(ObjectNode statementNode) {
    String registration = statementNode.path("context").path("registration").asText(null);
    if (registration == null || registration.isBlank()) {
      return null;
    }
    return UUID.fromString(registration);
  }

  private String extractActor(ObjectNode statementNode) {
    JsonNode actor = statementNode.path("actor");
    if (actor.hasNonNull("mbox")) {
      return actor.path("mbox").asText();
    }
    if (actor.hasNonNull("account") && actor.path("account").hasNonNull("name")) {
      return actor.path("account").path("name").asText();
    }
    return null;
  }

  private List<ObjectNode> normalizeStatements(JsonNode payload) {
    if (payload.isArray()) {
      List<ObjectNode> statements = new ArrayList<>();
      for (JsonNode node : payload) {
        statements.add(normalizeSingleStatement(node));
      }
      if (statements.isEmpty()) {
        throw new IllegalArgumentException("At least one statement is required.");
      }
      return statements;
    }
    return List.of(normalizeSingleStatement(payload));
  }

  private ObjectNode normalizeSingleStatement(JsonNode payload) {
    if (!(payload instanceof ObjectNode statement)) {
      throw new IllegalArgumentException("Statement payload must be an object.");
    }
    if (!statement.hasNonNull("actor") || !statement.hasNonNull("verb") || !statement.hasNonNull("object")) {
      throw new IllegalArgumentException("Statement must include actor, verb, and object.");
    }
    return statement.deepCopy();
  }

  private UUID parseOrCreateId(String value) {
    if (value == null || value.isBlank()) {
      return UUID.randomUUID();
    }
    return UUID.fromString(value);
  }

  private String buildMore(StatementQueryFilters filters) {
    StringBuilder builder = new StringBuilder("/xapi/statements?");
    appendQuery(builder, "limit", String.valueOf(filters.limit()));
    appendQuery(builder, "offset", String.valueOf(filters.offset() + filters.limit()));
    appendQuery(builder, "ascending", String.valueOf(filters.ascending()));
    appendQuery(builder, "verb", filters.verb());
    appendQuery(builder, "activity", filters.activity());
    appendQuery(builder, "agent", filters.agentRaw());
    appendQuery(builder, "since", filters.since() == null ? null : filters.since().toString());
    appendQuery(builder, "until", filters.until() == null ? null : filters.until().toString());
    return builder.toString();
  }

  private void appendQuery(StringBuilder builder, String key, String value) {
    if (value == null || value.isBlank()) {
      return;
    }
    if (!builder.toString().endsWith("?")) {
      builder.append("&");
    }
    builder.append(key)
        .append("=")
        .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
  }

  public record StatementQueryFilters(
      String agentRaw,
      String agentMbox,
      String verb,
      String activity,
      OffsetDateTime since,
      OffsetDateTime until,
      UUID registration,
      int limit,
      int offset,
      boolean ascending) {}

  public record StatementQueryResult(
      List<JsonNode> statements,
      String more) {}

  public enum PutStatementResult {
    CREATED,
    IDEMPOTENT,
    CONFLICT
  }

  public record VerbBucket(
      String verb,
      long count) {}

  public record StatementFeedRow(
      UUID id,
      String actor,
      String verb,
      String objectId,
      OffsetDateTime stored,
      Map<String, Object> payload) {}
}
