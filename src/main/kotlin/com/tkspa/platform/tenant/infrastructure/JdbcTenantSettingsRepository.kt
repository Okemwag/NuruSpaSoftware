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

import com.tkspa.platform.tenant.domain.TenantSettingsRecord
import com.tkspa.platform.tenant.domain.TenantSettingsRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

@Repository
class JdbcTenantSettingsRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantSettingsRepository {
    override fun save(settings: TenantSettingsRecord): TenantSettingsRecord {
        jdbcTemplate.update(
            """
            INSERT INTO tenant_settings (id, tenant_id, country_code, currency_code, default_timezone, version)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (tenant_id) DO UPDATE SET
                country_code = EXCLUDED.country_code,
                currency_code = EXCLUDED.currency_code,
                default_timezone = EXCLUDED.default_timezone,
                updated_at = now(),
                version = tenant_settings.version + 1
            """.trimIndent(),
            settings.id,
            settings.tenantId,
            settings.countryCode,
            settings.currencyCode,
            settings.defaultTimezone,
            settings.version,
        )
        return findByTenantId(settings.tenantId) ?: settings
    }

    override fun findByTenantId(tenantId: UUID): TenantSettingsRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM tenant_settings WHERE tenant_id = ?",
                { rs, _ -> rs.toTenantSettingsRecord() },
                tenantId,
            ).firstOrNull()

    private fun ResultSet.toTenantSettingsRecord(): TenantSettingsRecord =
        TenantSettingsRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            countryCode = getString("country_code"),
            currencyCode = getString("currency_code"),
            defaultTimezone = getString("default_timezone"),
            version = getLong("version"),
        )
}

