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

package com.tkspa.platform.inventory.application

import com.tkspa.platform.inventory.domain.StockLedgerEntry
import com.tkspa.platform.inventory.domain.TransferOrder
import java.math.BigDecimal
import java.util.UUID

interface StockLedgerUseCase {
    fun recordAdjustment(command: RecordStockAdjustmentCommand): StockLedgerEntry

    fun recordServiceConsumption(command: RecordServiceConsumptionCommand): List<StockLedgerEntry>
}

interface StockTransferUseCase {
    fun requestTransfer(command: RequestStockTransferCommand): TransferOrder

    fun receiveTransfer(command: ReceiveStockTransferCommand): TransferOrder
}

interface RecordStockAdjustmentCommand {
    val tenantId: UUID
    val branchId: UUID
    val productId: UUID
    val quantityDelta: BigDecimal
    val reason: String
    val actorId: UUID
}

interface RecordServiceConsumptionCommand {
    val tenantId: UUID
    val branchId: UUID
    val bookingId: UUID
    val serviceId: UUID
    val actorId: UUID
}

interface RequestStockTransferCommand {
    val tenantId: UUID
    val sourceBranchId: UUID
    val destinationBranchId: UUID
    val actorId: UUID
}

interface ReceiveStockTransferCommand {
    val tenantId: UUID
    val transferOrderId: UUID
    val actorId: UUID
}
