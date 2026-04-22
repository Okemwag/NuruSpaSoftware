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

package com.tkspa.platform.support.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import java.time.Instant
import java.util.UUID

interface SupportSession :
    Identified,
    LifecycleRecord {
    val tenantId: UUID
    val supportUserId: UUID
    val reason: String
    val expiresAt: Instant
}

interface TenantDiagnostic : Identified {
    val tenantId: UUID
    val diagnosticType: String
    val status: String
    val summary: String
}
