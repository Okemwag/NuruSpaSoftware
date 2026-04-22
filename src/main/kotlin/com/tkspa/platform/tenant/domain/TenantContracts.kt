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

package com.tkspa.platform.tenant.domain

import com.tkspa.platform.common.domain.AuditableRecord
import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import com.tkspa.platform.common.domain.VersionedRecord
import java.util.UUID

interface Tenant :
    Identified,
    LifecycleRecord,
    VersionedRecord {
    val slug: String
    val legalName: String
    val displayName: String
}

interface Branch :
    Identified,
    TenantScoped,
    LifecycleRecord,
    AuditableRecord,
    VersionedRecord {
    val name: String
    val timezone: String
}

interface TenantSettings :
    Identified,
    TenantScoped,
    VersionedRecord {
    val countryCode: String
    val currencyCode: String
    val defaultTimezone: String
}

interface BranchPolicy :
    Identified,
    TenantScoped,
    VersionedRecord {
    val branchId: UUID
    val policyName: String
    val policyValue: String
}
