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

import com.tkspa.platform.common.domain.DomainValidation
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

object SubscriptionStatus {
    const val DRAFT = "draft"
    const val TRIALING = "trialing"
    const val ACTIVE = "active"
    const val GRACE_PERIOD = "grace_period"
    const val PAST_DUE = "past_due"
    const val SUSPENDED = "suspended"
    const val CANCELED = "canceled"

    val all = setOf(DRAFT, TRIALING, ACTIVE, GRACE_PERIOD, PAST_DUE, SUSPENDED, CANCELED)
}

object InvoiceStatus {
    const val DRAFT = "draft"
    const val OPEN = "open"
    const val PAID = "paid"
    const val VOID = "void"
    const val UNCOLLECTIBLE = "uncollectible"

    val all = setOf(DRAFT, OPEN, PAID, VOID, UNCOLLECTIBLE)
}

data class SubscriptionPlanRecord(
    override val id: UUID,
    override val code: String,
    override val name: String,
    override val monthlyPrice: BigDecimal,
    override val includedBranches: Int,
    override val includedStaffSeats: Int,
    override val status: String,
) : SubscriptionPlan {
    init {
        DomainValidation.requireSlug(code, "code")
        DomainValidation.requireNotBlank(name, "name")
        DomainValidation.requireOneOf(status, SubscriptionStatus.all, "status")
        require(monthlyPrice >= BigDecimal.ZERO) { "monthlyPrice cannot be negative." }
        require(includedBranches > 0) { "includedBranches must be positive." }
        require(includedStaffSeats > 0) { "includedStaffSeats must be positive." }
    }
}

data class TenantSubscriptionRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val planId: UUID,
    override val trialEndsAt: Instant?,
    override val currentPeriodEndsAt: Instant?,
    override val status: String,
) : TenantSubscription {
    init {
        DomainValidation.requireOneOf(status, SubscriptionStatus.all, "status")
        if (trialEndsAt != null && currentPeriodEndsAt != null) {
            require(!currentPeriodEndsAt.isBefore(trialEndsAt)) {
                "currentPeriodEndsAt cannot be before trialEndsAt."
            }
        }
    }
}

data class FeatureEntitlementRecord(
    override val id: UUID,
    override val planId: UUID,
    override val featureCode: String,
    override val limitValue: Long?,
) : FeatureEntitlement {
    init {
        DomainValidation.requireSlug(featureCode, "featureCode")
        limitValue?.let { require(it >= 0) { "limitValue cannot be negative." } }
    }
}

data class SubscriptionInvoiceRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val subscriptionId: UUID,
    override val amountDue: BigDecimal,
    override val currencyCode: String,
    override val dueAt: Instant,
    override val status: String,
) : SubscriptionInvoice {
    init {
        DomainValidation.requireOneOf(status, InvoiceStatus.all, "status")
        DomainValidation.requireNotBlank(currencyCode, "currencyCode")
        require(currencyCode.length == 3) { "currencyCode must use ISO-4217 format." }
        require(amountDue >= BigDecimal.ZERO) { "amountDue cannot be negative." }
    }
}
