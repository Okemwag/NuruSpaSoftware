CREATE TABLE platform_tenant_provisioning_requests (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(128) NOT NULL UNIQUE,
    request_fingerprint VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL,
    tenant_id UUID REFERENCES platform_tenants (id),
    error_code VARCHAR(64),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT platform_tenant_provisioning_requests_status_check CHECK (
        status IN ('processing', 'completed', 'failed')
    )
);

CREATE TABLE identity_user_accounts (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    phone_number VARCHAR(32),
    display_name VARCHAR(255) NOT NULL,
    identity_provider_subject VARCHAR(255),
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT identity_user_accounts_status_check CHECK (
        status IN ('invited', 'active', 'suspended', 'archived')
    ),
    CONSTRAINT identity_user_accounts_email_lowercase CHECK (email = lower(email))
);

CREATE TABLE identity_roles (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES platform_tenants (id),
    code VARCHAR(63) NOT NULL,
    name VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT identity_roles_code_format CHECK (code ~ '^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$'),
    CONSTRAINT identity_roles_unique_tenant_code UNIQUE (tenant_id, code)
);

CREATE TABLE identity_user_role_assignments (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES platform_tenants (id),
    user_id UUID NOT NULL REFERENCES identity_user_accounts (id),
    role_id UUID NOT NULL REFERENCES identity_roles (id),
    branch_id UUID REFERENCES platform_branches (id),
    effective_from TIMESTAMPTZ NOT NULL,
    effective_to TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT identity_user_role_assignments_effective_check CHECK (
        effective_to IS NULL OR effective_to > effective_from
    )
);

CREATE UNIQUE INDEX idx_identity_user_role_assignments_active_unique
    ON identity_user_role_assignments (tenant_id, user_id, role_id, COALESCE(branch_id, '00000000-0000-0000-0000-000000000000'::uuid))
    WHERE effective_to IS NULL;

ALTER TABLE identity_roles ENABLE ROW LEVEL SECURITY;
ALTER TABLE identity_user_role_assignments ENABLE ROW LEVEL SECURITY;

CREATE POLICY identity_roles_tenant_isolation
    ON identity_roles
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

CREATE POLICY identity_user_role_assignments_tenant_isolation
    ON identity_user_role_assignments
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

INSERT INTO subscription_plans (
    id,
    code,
    name,
    monthly_price,
    included_branches,
    included_staff_seats,
    status
)
VALUES (
    '11111111-1111-4111-8111-111111111111',
    'starter',
    'Starter',
    0.00,
    1,
    5,
    'active'
)
ON CONFLICT (code) DO NOTHING;

INSERT INTO feature_entitlements (id, plan_id, feature_code, limit_value)
VALUES
    (
        '11111111-1111-4111-8111-111111111112',
        '11111111-1111-4111-8111-111111111111',
        'branches',
        1
    ),
    (
        '11111111-1111-4111-8111-111111111113',
        '11111111-1111-4111-8111-111111111111',
        'staff-seats',
        5
    )
ON CONFLICT (plan_id, feature_code) DO NOTHING;
