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

package com.tkspa.platform.reporting.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.TenantScoped
import java.time.LocalDate
import java.util.UUID

interface ReportDefinition :
    Identified,
    TenantScoped {
    val code: String
    val name: String
    val category: String
}

interface DailyBranchKpiSnapshot :
    Identified,
    TenantScoped {
    val branchId: UUID
    val businessDate: LocalDate
    val metricCode: String
    val metricValue: String
}

interface AggregationJob :
    Identified,
    TenantScoped {
    val jobType: String
    val status: String
}
