CREATE TABLE tenant_settings (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL UNIQUE REFERENCES platform_tenants (id),
    country_code CHAR(2) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    default_timezone VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE tenant_branding (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL UNIQUE REFERENCES platform_tenants (id),
    logo_url TEXT,
    primary_color VARCHAR(7),
    receipt_footer TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT tenant_branding_primary_color_check CHECK (
        primary_color IS NULL OR primary_color ~ '^#[0-9A-Fa-f]{6}$'
    )
);

CREATE TABLE subscription_plans (
    id UUID PRIMARY KEY,
    code VARCHAR(63) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    monthly_price NUMERIC(12, 2) NOT NULL,
    included_branches INTEGER NOT NULL,
    included_staff_seats INTEGER NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT subscription_plans_code_format CHECK (code ~ '^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$'),
    CONSTRAINT subscription_plans_status_check CHECK (
        status IN ('draft', 'trialing', 'active', 'grace_period', 'past_due', 'suspended', 'canceled')
    ),
    CONSTRAINT subscription_plans_limits_check CHECK (included_branches > 0 AND included_staff_seats > 0),
    CONSTRAINT subscription_plans_price_check CHECK (monthly_price >= 0)
);

CREATE TABLE feature_entitlements (
    id UUID PRIMARY KEY,
    plan_id UUID NOT NULL REFERENCES subscription_plans (id),
    feature_code VARCHAR(63) NOT NULL,
    limit_value BIGINT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT feature_entitlements_feature_code_format CHECK (
        feature_code ~ '^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$'
    ),
    CONSTRAINT feature_entitlements_limit_check CHECK (limit_value IS NULL OR limit_value >= 0),
    CONSTRAINT feature_entitlements_unique_plan_feature UNIQUE (plan_id, feature_code)
);

CREATE TABLE tenant_subscriptions (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES platform_tenants (id),
    plan_id UUID NOT NULL REFERENCES subscription_plans (id),
    trial_ends_at TIMESTAMPTZ,
    current_period_ends_at TIMESTAMPTZ,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT tenant_subscriptions_status_check CHECK (
        status IN ('draft', 'trialing', 'active', 'grace_period', 'past_due', 'suspended', 'canceled')
    )
);

CREATE INDEX idx_tenant_subscriptions_tenant_status
    ON tenant_subscriptions (tenant_id, status);

CREATE UNIQUE INDEX idx_tenant_subscriptions_one_current
    ON tenant_subscriptions (tenant_id)
    WHERE status IN ('trialing', 'active', 'grace_period', 'past_due', 'suspended');

CREATE TABLE subscription_invoices (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES platform_tenants (id),
    subscription_id UUID NOT NULL REFERENCES tenant_subscriptions (id),
    amount_due NUMERIC(12, 2) NOT NULL,
    currency_code CHAR(3) NOT NULL,
    due_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT subscription_invoices_amount_check CHECK (amount_due >= 0),
    CONSTRAINT subscription_invoices_status_check CHECK (
        status IN ('draft', 'open', 'paid', 'void', 'uncollectible')
    )
);

CREATE INDEX idx_subscription_invoices_tenant_due_at
    ON subscription_invoices (tenant_id, due_at DESC);

ALTER TABLE tenant_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE tenant_branding ENABLE ROW LEVEL SECURITY;
ALTER TABLE tenant_subscriptions ENABLE ROW LEVEL SECURITY;
ALTER TABLE subscription_invoices ENABLE ROW LEVEL SECURITY;

CREATE POLICY tenant_settings_tenant_isolation
    ON tenant_settings
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

CREATE POLICY tenant_branding_tenant_isolation
    ON tenant_branding
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

CREATE POLICY tenant_subscriptions_tenant_isolation
    ON tenant_subscriptions
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());

CREATE POLICY subscription_invoices_tenant_isolation
    ON subscription_invoices
    USING (tenant_id = app_current_tenant_id())
    WITH CHECK (tenant_id = app_current_tenant_id());
