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

package com.tkspa.platform.platform.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import java.time.Instant
import java.util.UUID

interface PlatformTenant :
    Identified,
    LifecycleRecord {
    val slug: String
    val legalName: String
    val displayName: String
}

interface TenantDomainMapping :
    Identified,
    LifecycleRecord {
    val tenantId: UUID
    val host: String
    val domainType: String
    val verificationToken: String?
}

interface TenantBranding : Identified {
    val tenantId: UUID
    val logoUrl: String?
    val primaryColor: String?
    val receiptFooter: String?
}

interface TenantProvisioningRequest :
    Identified,
    LifecycleRecord {
    val idempotencyKey: String
    val requestFingerprint: String
    val tenantId: UUID?
    val errorCode: String?
    val createdAt: Instant
    val updatedAt: Instant
}
