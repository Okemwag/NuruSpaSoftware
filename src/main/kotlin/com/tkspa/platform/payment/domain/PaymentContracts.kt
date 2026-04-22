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

package com.tkspa.platform.payment.domain

import com.tkspa.platform.common.domain.BranchScoped
import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface Payment :
    Identified,
    BranchScoped,
    LifecycleRecord {
    val saleId: UUID
    val amount: BigDecimal
    val currencyCode: String
    val method: String
}

interface PaymentAttempt :
    Identified,
    BranchScoped,
    LifecycleRecord {
    val saleId: UUID
    val provider: String
    val idempotencyKey: String
    val providerReference: String?
    val amount: BigDecimal
    val expiresAt: Instant?
}

interface Refund :
    Identified,
    BranchScoped,
    LifecycleRecord {
    val paymentId: UUID
    val amount: BigDecimal
    val reason: String
    val requestedBy: UUID
}

interface ReconciliationRecord :
    Identified,
    BranchScoped,
    LifecycleRecord {
    val provider: String
    val providerReference: String
    val localPaymentId: UUID?
}
