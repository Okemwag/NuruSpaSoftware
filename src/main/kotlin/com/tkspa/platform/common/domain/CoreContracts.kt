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

interface Identified {
    val id: UUID
}

interface TenantScoped {
    val tenantId: UUID
}

interface BranchScoped : TenantScoped {
    val branchId: UUID
}

interface AuditableRecord {
    val createdAt: Instant
    val updatedAt: Instant
    val createdBy: UUID?
}

interface VersionedRecord {
    val version: Long
}

interface LifecycleRecord {
    val status: String
}
