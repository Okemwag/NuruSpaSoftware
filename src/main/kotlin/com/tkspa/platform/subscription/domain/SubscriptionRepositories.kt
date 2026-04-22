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

import java.util.UUID

interface SubscriptionPlanRepository {
    fun save(plan: SubscriptionPlanRecord): SubscriptionPlanRecord

    fun findByCode(code: String): SubscriptionPlanRecord?

    fun findById(id: UUID): SubscriptionPlanRecord?
}

interface FeatureEntitlementRepository {
    fun save(entitlement: FeatureEntitlementRecord): FeatureEntitlementRecord

    fun findByPlanId(planId: UUID): List<FeatureEntitlementRecord>
}

interface TenantSubscriptionRepository {
    fun save(subscription: TenantSubscriptionRecord): TenantSubscriptionRecord

    fun findCurrentByTenantId(tenantId: UUID): TenantSubscriptionRecord?
}

interface SubscriptionInvoiceRepository {
    fun save(invoice: SubscriptionInvoiceRecord): SubscriptionInvoiceRecord

    fun findByTenantId(tenantId: UUID): List<SubscriptionInvoiceRecord>
}

