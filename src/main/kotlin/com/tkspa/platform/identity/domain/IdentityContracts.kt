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

package com.tkspa.platform.identity.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.time.Instant
import java.util.UUID

interface UserAccount :
    Identified,
    LifecycleRecord {
    val email: String
    val phoneNumber: String?
    val displayName: String
    val identityProviderSubject: String?
}

interface Role :
    Identified,
    TenantScoped {
    val code: String
    val name: String
}

interface Permission : Identified {
    val code: String
    val description: String
}

interface UserRoleAssignment :
    Identified,
    TenantScoped {
    val userId: UUID
    val roleId: UUID
    val branchId: UUID?
    val effectiveFrom: Instant
    val effectiveTo: Instant?
}
