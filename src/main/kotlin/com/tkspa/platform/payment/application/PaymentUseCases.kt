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

package com.tkspa.platform.payment.application

import com.tkspa.platform.payment.domain.PaymentAttempt
import com.tkspa.platform.payment.domain.Refund
import java.math.BigDecimal
import java.util.UUID

interface PaymentInitiationUseCase {
    fun initiatePayment(command: InitiatePaymentCommand): PaymentAttempt
}

interface PaymentCallbackUseCase {
    fun acceptProviderCallback(command: ProviderCallbackCommand)
}

interface RefundUseCase {
    fun requestRefund(command: RequestRefundCommand): Refund
}

interface InitiatePaymentCommand {
    val tenantId: UUID
    val branchId: UUID
    val saleId: UUID
    val amount: BigDecimal
    val currencyCode: String
    val method: String
    val idempotencyKey: String
    val actorId: UUID?
}

interface ProviderCallbackCommand {
    val provider: String
    val providerReference: String
    val rawPayload: String
    val signature: String?
}

interface RequestRefundCommand {
    val tenantId: UUID
    val branchId: UUID
    val paymentId: UUID
    val amount: BigDecimal
    val reason: String
    val actorId: UUID
}
