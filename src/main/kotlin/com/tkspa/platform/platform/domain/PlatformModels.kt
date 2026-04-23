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

package com.tkspa.platform.platform.domain

import com.tkspa.platform.common.domain.DomainValidation
import com.tkspa.platform.tenant.domain.TenantStatus
import java.time.Instant
import java.util.UUID

object TenantDomainType {
    const val PLATFORM_SUBDOMAIN = "platform_subdomain"
    const val CUSTOM_DOMAIN = "custom_domain"

    val all = setOf(PLATFORM_SUBDOMAIN, CUSTOM_DOMAIN)
}

object TenantDomainStatus {
    const val PENDING_VERIFICATION = "pending_verification"
    const val VERIFIED = "verified"
    const val ACTIVE = "active"
    const val SUSPENDED = "suspended"
    const val ARCHIVED = "archived"

    val all = setOf(PENDING_VERIFICATION, VERIFIED, ACTIVE, SUSPENDED, ARCHIVED)
}

data class PlatformTenantRecord(
    override val id: UUID,
    override val slug: String,
    override val legalName: String,
    override val displayName: String,
    override val status: String,
) : PlatformTenant {
    init {
        DomainValidation.requireSlug(slug)
        DomainValidation.requireNotBlank(legalName, "legalName")
        DomainValidation.requireNotBlank(displayName, "displayName")
        DomainValidation.requireOneOf(status, TenantStatus.all, "status")
    }
}

data class TenantDomainMappingRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val host: String,
    override val domainType: String,
    override val status: String,
    override val verificationToken: String?,
) : TenantDomainMapping {
    init {
        DomainValidation.requireNotBlank(host, "host")
        DomainValidation.requireOneOf(domainType, TenantDomainType.all, "domainType")
        DomainValidation.requireOneOf(status, TenantDomainStatus.all, "status")
        require(host == host.lowercase()) { "host must be lowercase." }
        require("." in host) { "host must be a fully qualified hostname." }
    }
}

data class TenantBrandingRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val logoUrl: String?,
    override val primaryColor: String?,
    override val receiptFooter: String?,
) : TenantBranding {
    init {
        primaryColor?.let {
            require(Regex("^#[0-9A-Fa-f]{6}$").matches(it)) {
                "primaryColor must be a 6-character hex color."
            }
        }
    }
}

object TenantProvisioningRequestStatus {
    const val PROCESSING = "processing"
    const val COMPLETED = "completed"
    const val FAILED = "failed"

    val all = setOf(PROCESSING, COMPLETED, FAILED)
}

data class TenantProvisioningRequestRecord(
    override val id: UUID,
    override val idempotencyKey: String,
    override val requestFingerprint: String,
    override val status: String,
    override val tenantId: UUID?,
    override val errorCode: String?,
    override val createdAt: Instant,
    override val updatedAt: Instant,
) : TenantProvisioningRequest {
    init {
        DomainValidation.requireNotBlank(idempotencyKey, "idempotencyKey")
        DomainValidation.requireNotBlank(requestFingerprint, "requestFingerprint")
        DomainValidation.requireOneOf(status, TenantProvisioningRequestStatus.all, "status")
        require(idempotencyKey.length <= 128) { "idempotencyKey cannot exceed 128 characters." }
    }
}
