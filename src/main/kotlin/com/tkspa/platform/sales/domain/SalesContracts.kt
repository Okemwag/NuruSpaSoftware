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

package com.tkspa.platform.sales.domain

import com.tkspa.platform.common.domain.BranchScoped
import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import java.math.BigDecimal
import java.util.UUID

interface Sale :
    Identified,
    BranchScoped,
    LifecycleRecord {
    val customerId: UUID?
    val bookingId: UUID?
    val subtotal: BigDecimal
    val discountTotal: BigDecimal
    val taxTotal: BigDecimal
    val grandTotal: BigDecimal
    val currencyCode: String
}

interface SaleLine :
    Identified,
    BranchScoped {
    val saleId: UUID
    val itemType: String
    val itemId: UUID
    val quantity: BigDecimal
    val unitPrice: BigDecimal
    val total: BigDecimal
}

interface DiscountApproval :
    Identified,
    BranchScoped {
    val saleId: UUID
    val discountAmount: BigDecimal
    val requestedBy: UUID
    val approvedBy: UUID?
    val reason: String
}
