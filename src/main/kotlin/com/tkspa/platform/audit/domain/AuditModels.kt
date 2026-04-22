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

import com.tkspa.platform.common.domain.DomainValidation
import java.time.Instant
import java.util.UUID

object SecurityEventSeverity {
    const val INFO = "info"
    const val WARNING = "warning"
    const val HIGH = "high"
    const val CRITICAL = "critical"

    val all = setOf(INFO, WARNING, HIGH, CRITICAL)
}

data class AuditEntryRecord(
    override val id: UUID,
    override val tenantId: UUID?,
    override val branchId: UUID?,
    override val actorId: UUID?,
    override val actorType: String,
    override val action: String,
    override val entityType: String,
    override val entityId: UUID?,
    override val reason: String?,
    val beforeState: String?,
    val afterState: String?,
    val sourceIp: String?,
    val userAgent: String?,
    val supportSessionId: UUID?,
    override val createdAt: Instant,
) : AuditEntry {
    init {
        DomainValidation.requireNotBlank(actorType, "actorType")
        DomainValidation.requireNotBlank(action, "action")
        DomainValidation.requireNotBlank(entityType, "entityType")
    }
}

data class SecurityEventRecord(
    override val id: UUID,
    override val tenantId: UUID?,
    override val actorId: UUID?,
    override val eventType: String,
    override val severity: String,
    val details: String,
    override val createdAt: Instant,
) : SecurityEvent {
    init {
        DomainValidation.requireNotBlank(eventType, "eventType")
        DomainValidation.requireNotBlank(details, "details")
        DomainValidation.requireOneOf(severity, SecurityEventSeverity.all, "severity")
    }
}
