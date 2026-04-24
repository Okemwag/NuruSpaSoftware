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

object TenantResolutionErrorCatalog {
    fun httpStatus(state: TenantResolutionState): Int =
        when (state) {
            TenantResolutionState.UNKNOWN_HOST -> 404
            TenantResolutionState.DOMAIN_PENDING_VERIFICATION -> 423
            TenantResolutionState.DOMAIN_VERIFIED_INACTIVE -> 423
            TenantResolutionState.DOMAIN_SUSPENDED -> 423
            TenantResolutionState.DOMAIN_ARCHIVED -> 410
            TenantResolutionState.TENANT_SUSPENDED -> 423
            TenantResolutionState.TENANT_ARCHIVED -> 410
            TenantResolutionState.TENANT_INACTIVE -> 423
            TenantResolutionState.PLATFORM_HOST,
            TenantResolutionState.ACTIVE,
            -> 200
        }

    fun code(state: TenantResolutionState): String =
        when (state) {
            TenantResolutionState.UNKNOWN_HOST -> "tenant_host_unknown"
            TenantResolutionState.DOMAIN_PENDING_VERIFICATION -> "tenant_domain_pending_verification"
            TenantResolutionState.DOMAIN_VERIFIED_INACTIVE -> "tenant_domain_verified_inactive"
            TenantResolutionState.DOMAIN_SUSPENDED -> "tenant_domain_suspended"
            TenantResolutionState.DOMAIN_ARCHIVED -> "tenant_domain_archived"
            TenantResolutionState.TENANT_SUSPENDED -> "tenant_suspended"
            TenantResolutionState.TENANT_ARCHIVED -> "tenant_archived"
            TenantResolutionState.TENANT_INACTIVE -> "tenant_inactive"
            TenantResolutionState.PLATFORM_HOST,
            TenantResolutionState.ACTIVE,
            -> "tenant_host_active"
        }

    fun message(state: TenantResolutionState): String =
        when (state) {
            TenantResolutionState.UNKNOWN_HOST -> "Tenant host was not found."
            TenantResolutionState.DOMAIN_PENDING_VERIFICATION -> "Tenant domain is pending verification."
            TenantResolutionState.DOMAIN_VERIFIED_INACTIVE -> "Tenant domain is verified but not active."
            TenantResolutionState.DOMAIN_SUSPENDED -> "Tenant domain is suspended."
            TenantResolutionState.DOMAIN_ARCHIVED -> "Tenant domain is archived."
            TenantResolutionState.TENANT_SUSPENDED -> "Tenant is suspended."
            TenantResolutionState.TENANT_ARCHIVED -> "Tenant is archived."
            TenantResolutionState.TENANT_INACTIVE -> "Tenant is not active."
            TenantResolutionState.PLATFORM_HOST,
            TenantResolutionState.ACTIVE,
            -> "Tenant host is active."
        }
}
