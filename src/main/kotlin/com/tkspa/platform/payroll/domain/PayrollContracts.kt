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

package com.tkspa.platform.payroll.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

interface CommissionRule :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val code: String
    val effectiveFrom: LocalDate
    val effectiveTo: LocalDate?
}

interface CommissionLine :
    Identified,
    TenantScoped {
    val staffMemberId: UUID
    val saleLineId: UUID
    val ruleId: UUID
    val basisAmount: BigDecimal
    val commissionAmount: BigDecimal
}

interface CommissionRun :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val periodStart: LocalDate
    val periodEnd: LocalDate
    val createdBy: UUID
}

interface PayrollExport :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val commissionRunId: UUID
    val format: String
}
