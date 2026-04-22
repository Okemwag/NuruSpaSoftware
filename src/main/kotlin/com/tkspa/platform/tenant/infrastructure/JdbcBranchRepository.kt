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

import com.tkspa.platform.tenant.domain.BranchRecord
import com.tkspa.platform.tenant.domain.BranchRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.util.UUID

@Repository
class JdbcBranchRepository(
    private val jdbcTemplate: JdbcTemplate,
) : BranchRepository {
    override fun save(branch: BranchRecord): BranchRecord {
        jdbcTemplate.update(
            """
            INSERT INTO platform_branches (
                id, tenant_id, name, status, timezone, created_at, updated_at, version
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                name = EXCLUDED.name,
                status = EXCLUDED.status,
                timezone = EXCLUDED.timezone,
                updated_at = now(),
                version = platform_branches.version + 1
            """.trimIndent(),
            branch.id,
            branch.tenantId,
            branch.name,
            branch.status,
            branch.timezone,
            Timestamp.from(branch.createdAt),
            Timestamp.from(branch.updatedAt),
            branch.version,
        )
        return findById(branch.tenantId, branch.id) ?: branch
    }

    override fun findById(
        tenantId: UUID,
        id: UUID,
    ): BranchRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM platform_branches WHERE tenant_id = ? AND id = ?",
                { rs, _ -> rs.toBranchRecord() },
                tenantId,
                id,
            ).firstOrNull()

    override fun findByTenantId(tenantId: UUID): List<BranchRecord> =
        jdbcTemplate.query(
            "SELECT * FROM platform_branches WHERE tenant_id = ? ORDER BY name",
            { rs, _ -> rs.toBranchRecord() },
            tenantId,
        )

    private fun ResultSet.toBranchRecord(): BranchRecord =
        BranchRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            name = getString("name"),
            status = getString("status"),
            timezone = getString("timezone"),
            createdAt = getTimestamp("created_at").toInstant(),
            updatedAt = getTimestamp("updated_at").toInstant(),
            createdBy = null,
            version = getLong("version"),
        )
}

