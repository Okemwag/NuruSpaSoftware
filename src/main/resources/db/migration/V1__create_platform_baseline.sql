CREATE TABLE platform_tenants (
    id UUID PRIMARY KEY,
    slug VARCHAR(63) NOT NULL UNIQUE,
    legal_name VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT platform_tenants_slug_format CHECK (slug ~ '^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$')
);

CREATE TABLE platform_tenant_domains (
    id UUID PRIMARY KEY,
    tenant_id UUID NOT NULL REFERENCES platform_tenants (id),
    host VARCHAR(255) NOT NULL UNIQUE,
    domain_type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    verification_token VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT platform_tenant_domains_type_check CHECK (domain_type IN ('platform_subdomain', 'custom_domain')),
    CONSTRAINT platform_tenant_domains_status_check CHECK (status IN ('pending_verification', 'verified', 'active', 'suspended', 'archived'))
);
