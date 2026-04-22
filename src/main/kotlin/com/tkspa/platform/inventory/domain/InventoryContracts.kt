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

package com.tkspa.platform.inventory.domain

import com.tkspa.platform.common.domain.BranchScoped
import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.TenantScoped
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

interface Product :
    Identified,
    TenantScoped {
    val sku: String
    val name: String
    val productType: String
    val unitOfMeasure: String
}

interface ProductBatch :
    Identified,
    BranchScoped {
    val productId: UUID
    val batchNumber: String?
    val expiresOn: LocalDate?
}

interface StockLedgerEntry :
    Identified,
    BranchScoped {
    val productId: UUID
    val batchId: UUID?
    val entryType: String
    val quantityDelta: BigDecimal
    val referenceType: String?
    val referenceId: UUID?
}

interface TransferOrder :
    Identified,
    TenantScoped {
    val sourceBranchId: UUID
    val destinationBranchId: UUID
    val status: String
}
