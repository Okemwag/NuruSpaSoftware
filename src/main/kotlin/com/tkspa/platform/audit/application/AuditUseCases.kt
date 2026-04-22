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

package com.tkspa.platform.audit.application

import java.util.UUID

interface AuditTrailUseCase {
    fun recordAuditEntry(command: RecordAuditEntryCommand)
}

interface SecurityEventUseCase {
    fun recordSecurityEvent(command: RecordSecurityEventCommand)
}

interface RecordAuditEntryCommand {
    val tenantId: UUID?
    val branchId: UUID?
    val actorId: UUID?
    val action: String
    val entityType: String
    val entityId: UUID?
    val beforeState: String?
    val afterState: String?
    val reason: String?
}

interface RecordSecurityEventCommand {
    val tenantId: UUID?
    val actorId: UUID?
    val eventType: String
    val severity: String
    val details: String
}
