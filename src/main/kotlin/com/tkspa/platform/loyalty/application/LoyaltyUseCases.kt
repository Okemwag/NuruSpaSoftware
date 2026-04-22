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

package com.tkspa.platform.loyalty.application

import com.tkspa.platform.loyalty.domain.GiftCard
import com.tkspa.platform.loyalty.domain.PointsLedgerEntry
import java.math.BigDecimal
import java.util.UUID

interface LoyaltyUseCase {
    fun accruePoints(command: AccruePointsCommand): PointsLedgerEntry

    fun redeemPoints(command: RedeemPointsCommand): PointsLedgerEntry
}

interface GiftCardUseCase {
    fun issueGiftCard(command: IssueGiftCardCommand): GiftCard
}

interface AccruePointsCommand {
    val tenantId: UUID
    val customerId: UUID
    val points: Long
    val reason: String
    val referenceId: UUID?
}

interface RedeemPointsCommand : AccruePointsCommand

interface IssueGiftCardCommand {
    val tenantId: UUID
    val customerId: UUID?
    val amount: BigDecimal
    val currencyCode: String
    val actorId: UUID
}
