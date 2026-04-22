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

package com.tkspa.platform.loyalty.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface LoyaltyAccount :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val customerId: UUID
}

interface PointsLedgerEntry :
    Identified,
    TenantScoped {
    val loyaltyAccountId: UUID
    val pointsDelta: Long
    val reason: String
    val referenceId: UUID?
}

interface GiftCard :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val code: String
    val originalValue: BigDecimal
    val currencyCode: String
    val expiresAt: Instant?
}

interface PackageEntitlement :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val customerId: UUID
    val packageCode: String
    val remainingUses: Int
}
