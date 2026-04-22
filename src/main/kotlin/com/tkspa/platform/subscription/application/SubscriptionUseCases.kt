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

package com.tkspa.platform.subscription.application

import com.tkspa.platform.subscription.domain.TenantSubscription
import java.util.UUID

interface SubscriptionLifecycleUseCase {
    fun startTrial(command: StartTrialCommand): TenantSubscription

    fun changePlan(command: ChangePlanCommand): TenantSubscription

    fun suspendTenant(command: SuspendTenantSubscriptionCommand): TenantSubscription
}

interface EntitlementPolicy {
    fun isFeatureEnabled(query: EntitlementQuery): Boolean

    fun assertWithinLimit(query: UsageLimitQuery)
}

interface StartTrialCommand {
    val tenantId: UUID
    val planCode: String
}

interface ChangePlanCommand {
    val tenantId: UUID
    val planCode: String
    val actorId: UUID
}

interface SuspendTenantSubscriptionCommand {
    val tenantId: UUID
    val reason: String
    val actorId: UUID
}

interface EntitlementQuery {
    val tenantId: UUID
    val featureCode: String
}

interface UsageLimitQuery {
    val tenantId: UUID
    val featureCode: String
    val requestedUsage: Long
}
