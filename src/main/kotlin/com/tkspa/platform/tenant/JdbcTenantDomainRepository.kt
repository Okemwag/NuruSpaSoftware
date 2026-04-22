/*
 * Copyright (c) 2026 Okemwag.
 *
 * This source code is proprietary and confidential.
 * Unauthorized copying, distribution, modification, disclosure, or use of this
 * file, via any medium, is strictly prohibited without prior written permission.
 *
 * Project: TK Spa Platform
 * Author: Okemwag
 */

package com.tkspa.platform.tenant

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet

@Repository
class JdbcTenantDomainRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantDomainRepository {
    override fun findActiveByHost(host: String): TenantDomain? =
        jdbcTemplate
            .query(
                """
                SELECT
                    t.id AS tenant_id,
                    t.slug AS tenant_slug,
                    d.host AS host,
                    d.domain_type AS domain_type,
                    d.status AS domain_status
                FROM platform_tenant_domains d
                JOIN platform_tenants t ON t.id = d.tenant_id
                WHERE lower(d.host) = lower(?)
                  AND d.status = 'active'
                  AND t.status IN ('trialing', 'active')
                LIMIT 1
                """.trimIndent(),
                { rs, _ -> rs.toTenantDomain() },
                host,
            ).firstOrNull()

    private fun ResultSet.toTenantDomain(): TenantDomain =
        TenantDomain(
            tenantId = getObject("tenant_id", java.util.UUID::class.java),
            tenantSlug = getString("tenant_slug"),
            host = getString("host"),
            domainType = getString("domain_type"),
            status = getString("domain_status"),
        )
}
