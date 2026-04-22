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

package com.tkspa.platform.audit.infrastructure

import com.tkspa.platform.audit.domain.AuditEntryRecord
import com.tkspa.platform.audit.domain.AuditEntryRepository
import com.tkspa.platform.audit.domain.SecurityEventRecord
import com.tkspa.platform.audit.domain.SecurityEventRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp

@Repository
class JdbcAuditEntryRepository(
    private val jdbcTemplate: JdbcTemplate,
) : AuditEntryRepository {
    override fun append(entry: AuditEntryRecord): AuditEntryRecord {
        jdbcTemplate.update(
            """
            INSERT INTO audit_entries (
                id, tenant_id, branch_id, actor_id, actor_type, action, entity_type,
                entity_id, before_state, after_state, reason, source_ip, user_agent,
                support_session_id, created_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?::jsonb, ?, ?::inet, ?, ?, ?)
            """.trimIndent(),
            entry.id,
            entry.tenantId,
            entry.branchId,
            entry.actorId,
            entry.actorType,
            entry.action,
            entry.entityType,
            entry.entityId,
            entry.beforeState,
            entry.afterState,
            entry.reason,
            entry.sourceIp,
            entry.userAgent,
            entry.supportSessionId,
            Timestamp.from(entry.createdAt),
        )
        return entry
    }
}

@Repository
class JdbcSecurityEventRepository(
    private val jdbcTemplate: JdbcTemplate,
) : SecurityEventRepository {
    override fun append(event: SecurityEventRecord): SecurityEventRecord {
        jdbcTemplate.update(
            """
            INSERT INTO audit_entries (
                id, tenant_id, actor_id, actor_type, action, entity_type,
                entity_id, after_state, reason, created_at
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?, ?)
            """.trimIndent(),
            event.id,
            event.tenantId,
            event.actorId,
            "system",
            event.eventType,
            "security_event",
            event.id,
            """{"severity":"${event.severity}","details":"${event.details}"}""",
            event.details,
            Timestamp.from(event.createdAt),
        )
        return event
    }
}
