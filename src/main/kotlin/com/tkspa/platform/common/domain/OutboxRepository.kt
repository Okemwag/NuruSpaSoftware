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

package com.tkspa.platform.common.domain

import java.time.Instant
import java.util.UUID

interface OutboxRepository {
    fun append(message: OutboxMessageRecord): OutboxMessageRecord

    fun findPending(
        limit: Int,
        now: Instant,
    ): List<OutboxMessageRecord>

    fun markPublished(
        id: UUID,
        publishedAt: Instant,
    )

    fun markFailed(
        id: UUID,
        nextAttemptAt: Instant,
    )
}
