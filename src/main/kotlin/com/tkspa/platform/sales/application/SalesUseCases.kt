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

package com.tkspa.platform.sales.application

import com.tkspa.platform.sales.domain.Sale
import java.math.BigDecimal
import java.util.UUID

interface CheckoutUseCase {
    fun openSale(command: OpenSaleCommand): Sale

    fun addLine(command: AddSaleLineCommand): Sale

    fun closeSale(command: CloseSaleCommand): Sale
}

interface OpenSaleCommand {
    val tenantId: UUID
    val branchId: UUID
    val customerId: UUID?
    val bookingId: UUID?
    val actorId: UUID
}

interface AddSaleLineCommand {
    val tenantId: UUID
    val branchId: UUID
    val saleId: UUID
    val itemType: String
    val itemId: UUID
    val quantity: BigDecimal
    val unitPrice: BigDecimal
    val actorId: UUID
}

interface CloseSaleCommand {
    val tenantId: UUID
    val branchId: UUID
    val saleId: UUID
    val actorId: UUID
}
