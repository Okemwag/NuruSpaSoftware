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

package com.tkspa.platform.audit.domain

import com.tkspa.platform.common.domain.Identified
import java.time.Instant
import java.util.UUID

interface AuditEntry : Identified {
    val tenantId: UUID?
    val branchId: UUID?
    val actorId: UUID?
    val actorType: String
    val action: String
    val entityType: String
    val entityId: UUID?
    val reason: String?
    val createdAt: Instant
}

interface SecurityEvent : Identified {
    val tenantId: UUID?
    val actorId: UUID?
    val eventType: String
    val severity: String
    val createdAt: Instant
}
