CREATE INDEX idx_stmt_verb ON lrs_statements(verb_id);
CREATE INDEX idx_stmt_actor ON lrs_statements(actor_mbox);
CREATE INDEX idx_stmt_object ON lrs_statements(object_id);
CREATE INDEX idx_stmt_stored ON lrs_statements(stored DESC);
CREATE INDEX idx_stmt_registration ON lrs_statements(registration);
CREATE INDEX idx_stmt_payload_gin ON lrs_statements USING GIN(payload);

CREATE INDEX idx_credential_active ON lrs_credentials(revoked, created_at DESC);

CREATE INDEX idx_activity_state_updated ON lrs_activity_state(updated DESC);
CREATE INDEX idx_activity_profile_updated ON lrs_activity_profile(updated DESC);
CREATE INDEX idx_agent_profile_updated ON lrs_agent_profile(updated DESC);
