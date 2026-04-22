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

package com.tkspa.platform.cash.application

import com.tkspa.platform.cash.domain.CashDrawerSession
import java.math.BigDecimal
import java.util.UUID

interface CashDrawerUseCase {
    fun openDrawer(command: OpenDrawerCommand): CashDrawerSession

    fun recordCashEntry(command: RecordCashEntryCommand): CashDrawerSession

    fun closeDrawer(command: CloseDrawerCommand): CashDrawerSession
}

interface OpenDrawerCommand {
    val tenantId: UUID
    val branchId: UUID
    val openingFloat: BigDecimal
    val actorId: UUID
}

interface RecordCashEntryCommand {
    val tenantId: UUID
    val branchId: UUID
    val drawerSessionId: UUID
    val entryType: String
    val amount: BigDecimal
    val reason: String?
    val actorId: UUID
}

interface CloseDrawerCommand {
    val tenantId: UUID
    val branchId: UUID
    val drawerSessionId: UUID
    val actualCash: BigDecimal
    val actorId: UUID
}
