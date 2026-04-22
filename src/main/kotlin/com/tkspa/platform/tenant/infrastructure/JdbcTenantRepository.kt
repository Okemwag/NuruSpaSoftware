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

package com.tkspa.platform.tenant.infrastructure

import com.tkspa.platform.tenant.domain.TenantRecord
import com.tkspa.platform.tenant.domain.TenantRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

@Repository
class JdbcTenantRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantRepository {
    override fun save(tenant: TenantRecord): TenantRecord {
        jdbcTemplate.update(
            """
            INSERT INTO platform_tenants (id, slug, legal_name, display_name, status, version)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                slug = EXCLUDED.slug,
                legal_name = EXCLUDED.legal_name,
                display_name = EXCLUDED.display_name,
                status = EXCLUDED.status,
                updated_at = now(),
                version = platform_tenants.version + 1
            """.trimIndent(),
            tenant.id,
            tenant.slug,
            tenant.legalName,
            tenant.displayName,
            tenant.status,
            tenant.version,
        )
        return findById(tenant.id) ?: tenant
    }

    override fun findById(id: UUID): TenantRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM platform_tenants WHERE id = ?",
                { rs, _ -> rs.toTenantRecord() },
                id,
            ).firstOrNull()

    override fun findBySlug(slug: String): TenantRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM platform_tenants WHERE slug = ?",
                { rs, _ -> rs.toTenantRecord() },
                slug,
            ).firstOrNull()

    private fun ResultSet.toTenantRecord(): TenantRecord =
        TenantRecord(
            id = getObject("id", UUID::class.java),
            slug = getString("slug"),
            legalName = getString("legal_name"),
            displayName = getString("display_name"),
            status = getString("status"),
            version = getLong("version"),
        )
}

