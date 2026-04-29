CREATE TABLE lrs_statements (
  id UUID PRIMARY KEY,
  actor_mbox TEXT,
  verb_id TEXT NOT NULL,
  object_id TEXT NOT NULL,
  stored TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  timestamp TIMESTAMPTZ,
  registration UUID,
  payload JSONB NOT NULL
);

CREATE TABLE lrs_credentials (
  id UUID PRIMARY KEY,
  name TEXT NOT NULL UNIQUE,
  secret_hash TEXT NOT NULL,
  scopes TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  revoked BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE lrs_activity_state (
  activity_id TEXT NOT NULL,
  agent_mbox TEXT NOT NULL,
  state_id TEXT NOT NULL,
  registration UUID NOT NULL DEFAULT '00000000-0000-0000-0000-000000000000',
  document JSONB NOT NULL,
  updated TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (activity_id, agent_mbox, state_id, registration)
);

CREATE TABLE lrs_activity_profile (
  activity_id TEXT NOT NULL,
  profile_id TEXT NOT NULL,
  document JSONB NOT NULL,
  updated TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (activity_id, profile_id)
);

CREATE TABLE lrs_agent_profile (
  agent_mbox TEXT NOT NULL,
  profile_id TEXT NOT NULL,
  document JSONB NOT NULL,
  updated TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  PRIMARY KEY (agent_mbox, profile_id)
);
