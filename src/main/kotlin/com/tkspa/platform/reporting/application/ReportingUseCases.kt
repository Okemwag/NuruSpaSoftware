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

package com.tkspa.platform.reporting.application

import java.time.LocalDate
import java.util.UUID

interface ReportingUseCase {
    fun runReport(query: ReportQuery): ReportResult

    fun refreshSnapshot(command: RefreshSnapshotCommand)
}

interface ReportQuery {
    val tenantId: UUID
    val branchId: UUID?
    val reportCode: String
    val from: LocalDate
    val to: LocalDate
}

interface ReportResult {
    val reportCode: String
    val columns: List<String>
    val rows: List<Map<String, String>>
}

interface RefreshSnapshotCommand {
    val tenantId: UUID
    val businessDate: LocalDate
}
