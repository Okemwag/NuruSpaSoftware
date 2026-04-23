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

import com.tkspa.platform.platform.domain.TenantProvisioningRequestRecord
import com.tkspa.platform.platform.domain.TenantProvisioningRequestRepository
import com.tkspa.platform.platform.domain.TenantProvisioningRequestStatus
import org.springframework.dao.DuplicateKeyException
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

@Repository
class JdbcTenantProvisioningRequestRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantProvisioningRequestRepository {
    override fun createProcessing(
        idempotencyKey: String,
        requestFingerprint: String,
    ): TenantProvisioningRequestRecord {
        val now = Instant.now()
        return try {
            val request =
                TenantProvisioningRequestRecord(
                    id = UUID.randomUUID(),
                    idempotencyKey = idempotencyKey,
                    requestFingerprint = requestFingerprint,
                    status = TenantProvisioningRequestStatus.PROCESSING,
                    tenantId = null,
                    errorCode = null,
                    createdAt = now,
                    updatedAt = now,
                )
            jdbcTemplate.update(
                """
                INSERT INTO platform_tenant_provisioning_requests (
                    id, idempotency_key, request_fingerprint, status, created_at, updated_at
                )
                VALUES (?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                request.id,
                request.idempotencyKey,
                request.requestFingerprint,
                request.status,
                Timestamp.from(request.createdAt),
                Timestamp.from(request.updatedAt),
            )
            request
        } catch (_: DuplicateKeyException) {
            findByIdempotencyKeyForUpdate(idempotencyKey)
                ?: throw IllegalStateException("Provisioning request disappeared after duplicate key.")
        }
    }

    override fun findByIdempotencyKeyForUpdate(idempotencyKey: String): TenantProvisioningRequestRecord? =
        jdbcTemplate
            .query(
                """
                SELECT *
                FROM platform_tenant_provisioning_requests
                WHERE idempotency_key = ?
                FOR UPDATE
                """.trimIndent(),
                { rs, _ -> rs.toTenantProvisioningRequestRecord() },
                idempotencyKey,
            ).firstOrNull()

    override fun markCompleted(
        idempotencyKey: String,
        tenantId: UUID,
    ): TenantProvisioningRequestRecord {
        jdbcTemplate.update(
            """
            UPDATE platform_tenant_provisioning_requests
            SET status = ?, tenant_id = ?, error_code = NULL, updated_at = now()
            WHERE idempotency_key = ?
            """.trimIndent(),
            TenantProvisioningRequestStatus.COMPLETED,
            tenantId,
            idempotencyKey,
        )
        return findByIdempotencyKeyForUpdate(idempotencyKey)
            ?: throw IllegalStateException("Provisioning request disappeared after completion.")
    }

    override fun markFailed(
        idempotencyKey: String,
        errorCode: String,
    ): TenantProvisioningRequestRecord {
        jdbcTemplate.update(
            """
            UPDATE platform_tenant_provisioning_requests
            SET status = ?, error_code = ?, updated_at = now()
            WHERE idempotency_key = ?
            """.trimIndent(),
            TenantProvisioningRequestStatus.FAILED,
            errorCode,
            idempotencyKey,
        )
        return findByIdempotencyKeyForUpdate(idempotencyKey)
            ?: throw IllegalStateException("Provisioning request disappeared after failure.")
    }

    private fun ResultSet.toTenantProvisioningRequestRecord(): TenantProvisioningRequestRecord =
        TenantProvisioningRequestRecord(
            id = getObject("id", UUID::class.java),
            idempotencyKey = getString("idempotency_key"),
            requestFingerprint = getString("request_fingerprint"),
            status = getString("status"),
            tenantId = getObject("tenant_id", UUID::class.java),
            errorCode = getString("error_code"),
            createdAt = getTimestamp("created_at").toInstant(),
            updatedAt = getTimestamp("updated_at").toInstant(),
        )
}
