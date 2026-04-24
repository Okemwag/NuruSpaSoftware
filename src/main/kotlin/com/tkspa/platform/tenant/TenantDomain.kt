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

package com.tkspa.platform.tenant

import java.util.UUID

data class TenantDomain(
    val tenantId: UUID,
    val tenantSlug: String,
    val tenantStatus: String,
    val host: String,
    val domainType: String,
    val status: String,
)

enum class TenantHostKind {
    PLATFORM,
    TENANT,
    CUSTOM_DOMAIN,
    UNKNOWN,
}

enum class TenantResolutionState {
    PLATFORM_HOST,
    ACTIVE,
    UNKNOWN_HOST,
    DOMAIN_PENDING_VERIFICATION,
    DOMAIN_VERIFIED_INACTIVE,
    DOMAIN_SUSPENDED,
    DOMAIN_ARCHIVED,
    TENANT_SUSPENDED,
    TENANT_ARCHIVED,
    TENANT_INACTIVE,
}

data class TenantResolution(
    val host: String,
    val kind: TenantHostKind,
    val state: TenantResolutionState,
    val tenantDomain: TenantDomain?,
) {
    val tenantId: UUID? get() = tenantDomain?.tenantId
    val tenantSlug: String? get() = tenantDomain?.tenantSlug
    val domainStatus: String? get() = tenantDomain?.status
    val tenantStatus: String? get() = tenantDomain?.tenantStatus

    fun isTenantRoutable(): Boolean = state == TenantResolutionState.ACTIVE

    fun shouldBlockTenantRequest(): Boolean =
        kind in setOf(TenantHostKind.TENANT, TenantHostKind.CUSTOM_DOMAIN) && !isTenantRoutable()
}
