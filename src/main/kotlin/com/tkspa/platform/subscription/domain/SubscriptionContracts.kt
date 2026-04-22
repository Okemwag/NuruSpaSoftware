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

package com.tkspa.platform.subscription.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface SubscriptionPlan :
    Identified,
    LifecycleRecord {
    val code: String
    val name: String
    val monthlyPrice: BigDecimal
    val includedBranches: Int
    val includedStaffSeats: Int
}

interface TenantSubscription :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val planId: UUID
    val trialEndsAt: Instant?
    val currentPeriodEndsAt: Instant?
}

interface FeatureEntitlement : Identified {
    val planId: UUID
    val featureCode: String
    val limitValue: Long?
}

interface SubscriptionInvoice :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val subscriptionId: UUID
    val amountDue: BigDecimal
    val currencyCode: String
    val dueAt: Instant
}
