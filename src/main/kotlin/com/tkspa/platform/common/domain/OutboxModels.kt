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

object OutboxStatus {
    const val PENDING = "pending"
    const val PUBLISHING = "publishing"
    const val PUBLISHED = "published"
    const val FAILED = "failed"
    const val DEAD_LETTER = "dead_letter"

    val all = setOf(PENDING, PUBLISHING, PUBLISHED, FAILED, DEAD_LETTER)
}

data class OutboxMessageRecord(
    override val id: UUID,
    val aggregateType: String,
    val aggregateId: UUID,
    val eventType: String,
    val eventVersion: Int = 1,
    val payload: String,
    val headers: String = "{}",
    val status: String = OutboxStatus.PENDING,
    val attempts: Int = 0,
    val nextAttemptAt: Instant,
    val publishedAt: Instant?,
    val createdAt: Instant,
) : Identified {
    init {
        DomainValidation.requireNotBlank(aggregateType, "aggregateType")
        DomainValidation.requireNotBlank(eventType, "eventType")
        DomainValidation.requireNotBlank(payload, "payload")
        DomainValidation.requireOneOf(status, OutboxStatus.all, "status")
        require(eventVersion > 0) { "eventVersion must be positive." }
        require(attempts >= 0) { "attempts cannot be negative." }
    }
}
