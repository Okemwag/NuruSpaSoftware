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

package com.tkspa.platform.staff.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.time.Instant
import java.util.UUID

interface StaffMember :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val userId: UUID?
    val fullName: String
    val primaryBranchId: UUID
    val employmentStatus: String
}

interface Competency :
    Identified,
    TenantScoped {
    val code: String
    val name: String
}

interface StaffCompetency :
    Identified,
    TenantScoped {
    val staffMemberId: UUID
    val competencyId: UUID
    val level: String
}

interface Shift :
    Identified,
    TenantScoped {
    val branchId: UUID
    val staffMemberId: UUID
    val startsAt: Instant
    val endsAt: Instant
}
