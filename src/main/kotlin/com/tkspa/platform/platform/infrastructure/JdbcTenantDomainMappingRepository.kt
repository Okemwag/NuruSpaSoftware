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

package com.tkspa.platform.platform.infrastructure

import com.tkspa.platform.platform.domain.TenantDomainMappingRecord
import com.tkspa.platform.platform.domain.TenantDomainMappingRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

@Repository
class JdbcTenantDomainMappingRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantDomainMappingRepository {
    override fun save(domain: TenantDomainMappingRecord): TenantDomainMappingRecord {
        jdbcTemplate.update(
            """
            INSERT INTO platform_tenant_domains (
                id, tenant_id, host, domain_type, status, verification_token
            )
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                host = EXCLUDED.host,
                domain_type = EXCLUDED.domain_type,
                status = EXCLUDED.status,
                verification_token = EXCLUDED.verification_token,
                updated_at = now(),
                version = platform_tenant_domains.version + 1
            """.trimIndent(),
            domain.id,
            domain.tenantId,
            domain.host,
            domain.domainType,
            domain.status,
            domain.verificationToken,
        )
        return findByHost(domain.host) ?: domain
    }

    override fun findByHost(host: String): TenantDomainMappingRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM platform_tenant_domains WHERE lower(host) = lower(?)",
                { rs, _ -> rs.toTenantDomainMappingRecord() },
                host,
            ).firstOrNull()

    override fun findByTenantId(tenantId: UUID): List<TenantDomainMappingRecord> =
        jdbcTemplate.query(
            "SELECT * FROM platform_tenant_domains WHERE tenant_id = ? ORDER BY created_at",
            { rs, _ -> rs.toTenantDomainMappingRecord() },
            tenantId,
        )

    private fun ResultSet.toTenantDomainMappingRecord(): TenantDomainMappingRecord =
        TenantDomainMappingRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            host = getString("host"),
            domainType = getString("domain_type"),
            status = getString("status"),
            verificationToken = getString("verification_token"),
        )
}
