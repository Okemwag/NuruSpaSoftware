CREATE TABLE platform_branches (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES platform_tenants (id),
    name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    timezone VARCHAR(64) NOT NULL DEFAULT 'Africa/Nairobi',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT platform_branches_status_check CHECK (status IN ('active', 'suspended', 'archived'))
);

CREATE INDEX idx_platform_branches_tenant_id ON platform_branches (tenant_id);

CREATE TABLE outbox_messages (
    id UUID PRIMARY KEY,
    aggregate_type VARCHAR(128) NOT NULL,
    aggregate_id UUID NOT NULL,
    event_type VARCHAR(128) NOT NULL,
    event_version INTEGER NOT NULL DEFAULT 1,
    payload JSONB NOT NULL,
    headers JSONB NOT NULL DEFAULT '{}'::jsonb,
    status VARCHAR(32) NOT NULL DEFAULT 'pending',
    attempts INTEGER NOT NULL DEFAULT 0,
    next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT outbox_messages_status_check CHECK (status IN ('pending', 'publishing', 'published', 'failed', 'dead_letter'))
);

CREATE INDEX idx_outbox_messages_pending
    ON outbox_messages (status, next_attempt_at, created_at)
    WHERE status IN ('pending', 'failed');

CREATE TABLE audit_entries (
    id UUID PRIMARY KEY,
    tenant_id UUID,
    branch_id UUID,
    actor_id UUID,
    actor_type VARCHAR(64) NOT NULL,
    action VARCHAR(128) NOT NULL,
    entity_type VARCHAR(128) NOT NULL,
    entity_id UUID,
    before_state JSONB,
    after_state JSONB,
    reason TEXT,
    source_ip INET,
    user_agent TEXT,
    support_session_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_entries_tenant_created_at ON audit_entries (tenant_id, created_at DESC);
CREATE INDEX idx_audit_entries_entity ON audit_entries (entity_type, entity_id);

CREATE OR REPLACE FUNCTION app_current_tenant_id()
RETURNS UUID
LANGUAGE SQL
STABLE
AS $$
    SELECT NULLIF(current_setting('app.tenant_id', true), '')::uuid;
$$;

ALTER TABLE platform_branches ENABLE ROW LEVEL SECURITY;

CREATE POLICY platform_branches_tenant_isolation
    ON platform_branches
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());
