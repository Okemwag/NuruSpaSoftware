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

import com.tkspa.platform.platform.domain.PlatformTenant
import com.tkspa.platform.platform.domain.TenantDomainMapping
import java.util.UUID

interface TenantProvisioningUseCase {
    fun provisionTenant(command: ProvisionTenantCommand): PlatformTenant
}

interface TenantDomainManagementUseCase {
    fun reservePlatformSubdomain(command: ReservePlatformSubdomainCommand): TenantDomainMapping

    fun requestCustomDomain(command: RequestCustomDomainCommand): TenantDomainMapping
}

interface ProvisionTenantCommand {
    val slug: String
    val legalName: String
    val displayName: String
    val ownerEmail: String
}

interface ReservePlatformSubdomainCommand {
    val tenantId: UUID
    val slug: String
}

interface RequestCustomDomainCommand {
    val tenantId: UUID
    val host: String
}
