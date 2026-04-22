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

package com.tkspa.platform.payroll.application

import com.tkspa.platform.payroll.domain.CommissionRun
import com.tkspa.platform.payroll.domain.PayrollExport
import java.time.LocalDate
import java.util.UUID

interface CommissionUseCase {
    fun runCommission(command: RunCommissionCommand): CommissionRun

    fun disputeCommission(command: DisputeCommissionCommand)
}

interface PayrollExportUseCase {
    fun exportPayroll(command: ExportPayrollCommand): PayrollExport
}

interface RunCommissionCommand {
    val tenantId: UUID
    val periodStart: LocalDate
    val periodEnd: LocalDate
    val actorId: UUID
}

interface DisputeCommissionCommand {
    val tenantId: UUID
    val commissionLineId: UUID
    val reason: String
    val actorId: UUID
}

interface ExportPayrollCommand {
    val tenantId: UUID
    val commissionRunId: UUID
    val format: String
    val actorId: UUID
}
