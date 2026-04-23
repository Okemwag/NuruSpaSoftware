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

import org.springframework.stereotype.Service

@Service
class TenantDomainResolver(
    private val tenantDomainRepository: TenantDomainRepository,
) {
    fun resolve(
        hostHeader: String?,
        baseDomain: String,
    ): TenantResolution {
        val host = TenantHostResolver.normalizedHost(hostHeader)
        if (host.isBlank()) {
            return TenantResolution(host, TenantHostKind.UNKNOWN, TenantResolutionState.UNKNOWN_HOST, null)
        }

        if (TenantHostResolver.isPlatformHost(host, baseDomain)) {
            return TenantResolution(host, TenantHostKind.PLATFORM, TenantResolutionState.PLATFORM_HOST, null)
        }

        val domain = tenantDomainRepository.findByHost(host)
        if (domain == null) {
            val kind =
                if (TenantHostResolver.resolveTenantSlug(host, baseDomain) == null) {
                    TenantHostKind.UNKNOWN
                } else {
                    TenantHostKind.TENANT
                }
            return TenantResolution(host, kind, TenantResolutionState.UNKNOWN_HOST, null)
        }

        val kind =
            if (domain.domainType == "custom_domain") {
                TenantHostKind.CUSTOM_DOMAIN
            } else {
                TenantHostKind.TENANT
            }

        return TenantResolution(host, kind, domain.resolutionState(), domain)
    }

    private fun TenantDomain.resolutionState(): TenantResolutionState =
        when {
            tenantStatus == "suspended" -> TenantResolutionState.TENANT_SUSPENDED
            tenantStatus == "archived" -> TenantResolutionState.TENANT_ARCHIVED
            tenantStatus !in setOf("trialing", "active") -> TenantResolutionState.TENANT_INACTIVE
            status == "active" -> TenantResolutionState.ACTIVE
            status == "pending_verification" -> TenantResolutionState.DOMAIN_PENDING_VERIFICATION
            status == "verified" -> TenantResolutionState.DOMAIN_VERIFIED_INACTIVE
            status == "suspended" -> TenantResolutionState.DOMAIN_SUSPENDED
            status == "archived" -> TenantResolutionState.DOMAIN_ARCHIVED
            else -> TenantResolutionState.UNKNOWN_HOST
        }
}
