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

import com.tkspa.platform.platform.domain.TenantBrandingRecord
import com.tkspa.platform.platform.domain.TenantBrandingRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

@Repository
class JdbcTenantBrandingRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantBrandingRepository {
    override fun save(branding: TenantBrandingRecord): TenantBrandingRecord {
        jdbcTemplate.update(
            """
            INSERT INTO tenant_branding (id, tenant_id, logo_url, primary_color, receipt_footer)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (tenant_id) DO UPDATE SET
                logo_url = EXCLUDED.logo_url,
                primary_color = EXCLUDED.primary_color,
                receipt_footer = EXCLUDED.receipt_footer,
                updated_at = now(),
                version = tenant_branding.version + 1
            """.trimIndent(),
            branding.id,
            branding.tenantId,
            branding.logoUrl,
            branding.primaryColor,
            branding.receiptFooter,
        )
        return findByTenantId(branding.tenantId) ?: branding
    }

    override fun findByTenantId(tenantId: UUID): TenantBrandingRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM tenant_branding WHERE tenant_id = ?",
                { rs, _ -> rs.toTenantBrandingRecord() },
                tenantId,
            ).firstOrNull()

    private fun ResultSet.toTenantBrandingRecord(): TenantBrandingRecord =
        TenantBrandingRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            logoUrl = getString("logo_url"),
            primaryColor = getString("primary_color"),
            receiptFooter = getString("receipt_footer"),
        )
}
