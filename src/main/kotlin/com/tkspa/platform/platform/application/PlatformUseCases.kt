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

package com.tkspa.platform.platform.application

import com.tkspa.platform.platform.domain.TenantBranding
import com.tkspa.platform.platform.domain.TenantDomainMapping
import com.tkspa.platform.subscription.domain.TenantSubscription
import com.tkspa.platform.tenant.domain.Branch
import com.tkspa.platform.tenant.domain.Tenant
import com.tkspa.platform.tenant.domain.TenantSettings
import java.util.UUID

interface TenantProvisioningUseCase {
    fun provisionTenant(command: ProvisionTenantCommand): ProvisionedTenant
}

interface TenantDomainManagementUseCase {
    fun reservePlatformSubdomain(command: ReservePlatformSubdomainCommand): TenantDomainMapping

    fun requestCustomDomain(command: RequestCustomDomainCommand): TenantDomainMapping
}

interface ProvisionTenantCommand {
    val idempotencyKey: String
    val slug: String
    val legalName: String
    val displayName: String
    val ownerEmail: String
    val ownerDisplayName: String
    val defaultBranchName: String
    val countryCode: String
    val currencyCode: String
    val defaultTimezone: String
    val trialPlanCode: String
    val actorId: UUID?
    val actorType: String
    val sourceIp: String?
    val userAgent: String?
}

interface ReservePlatformSubdomainCommand {
    val tenantId: UUID
    val slug: String
}

interface RequestCustomDomainCommand {
    val tenantId: UUID
    val host: String
}

data class ProvisionedTenant(
    val tenant: Tenant,
    val primaryDomain: TenantDomainMapping,
    val defaultBranch: Branch,
    val settings: TenantSettings,
    val branding: TenantBranding,
    val subscription: TenantSubscription,
    val ownerUserId: UUID,
)
