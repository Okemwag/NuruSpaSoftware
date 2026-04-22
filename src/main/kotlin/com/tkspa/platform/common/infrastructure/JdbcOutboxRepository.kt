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

package com.tkspa.platform.common.infrastructure

import com.tkspa.platform.common.domain.OutboxMessageRecord
import com.tkspa.platform.common.domain.OutboxRepository
import com.tkspa.platform.common.domain.OutboxStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

@Repository
class JdbcOutboxRepository(
    private val jdbcTemplate: JdbcTemplate,
) : OutboxRepository {
    override fun append(message: OutboxMessageRecord): OutboxMessageRecord {
        jdbcTemplate.update(
            """
            INSERT INTO outbox_messages (
                id, aggregate_type, aggregate_id, event_type, event_version, payload,
                headers, status, attempts, next_attempt_at, published_at, created_at
            )
            VALUES (?, ?, ?, ?, ?, ?::jsonb, ?::jsonb, ?, ?, ?, ?, ?)
            """.trimIndent(),
            message.id,
            message.aggregateType,
            message.aggregateId,
            message.eventType,
            message.eventVersion,
            message.payload,
            message.headers,
            message.status,
            message.attempts,
            Timestamp.from(message.nextAttemptAt),
            message.publishedAt?.let(Timestamp::from),
            Timestamp.from(message.createdAt),
        )
        return message
    }

    override fun findPending(
        limit: Int,
        now: Instant,
    ): List<OutboxMessageRecord> =
        jdbcTemplate.query(
            """
            SELECT *
            FROM outbox_messages
            WHERE status IN (?, ?)
              AND next_attempt_at <= ?
            ORDER BY created_at
            LIMIT ?
            """.trimIndent(),
            { rs, _ -> rs.toOutboxMessageRecord() },
            OutboxStatus.PENDING,
            OutboxStatus.FAILED,
            Timestamp.from(now),
            limit,
        )

    override fun markPublished(
        id: UUID,
        publishedAt: Instant,
    ) {
        jdbcTemplate.update(
            """
            UPDATE outbox_messages
            SET status = ?, published_at = ?
            WHERE id = ?
            """.trimIndent(),
            OutboxStatus.PUBLISHED,
            Timestamp.from(publishedAt),
            id,
        )
    }

    override fun markFailed(
        id: UUID,
        nextAttemptAt: Instant,
    ) {
        jdbcTemplate.update(
            """
            UPDATE outbox_messages
            SET status = ?, attempts = attempts + 1, next_attempt_at = ?
            WHERE id = ?
            """.trimIndent(),
            OutboxStatus.FAILED,
            Timestamp.from(nextAttemptAt),
            id,
        )
    }

    private fun ResultSet.toOutboxMessageRecord(): OutboxMessageRecord =
        OutboxMessageRecord(
            id = getObject("id", UUID::class.java),
            aggregateType = getString("aggregate_type"),
            aggregateId = getObject("aggregate_id", UUID::class.java),
            eventType = getString("event_type"),
            eventVersion = getInt("event_version"),
            payload = getString("payload"),
            headers = getString("headers"),
            status = getString("status"),
            attempts = getInt("attempts"),
            nextAttemptAt = getTimestamp("next_attempt_at").toInstant(),
            publishedAt = getTimestamp("published_at")?.toInstant(),
            createdAt = getTimestamp("created_at").toInstant(),
        )
}

