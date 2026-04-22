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

package com.tkspa.platform.tenant.domain

import com.tkspa.platform.common.domain.DomainValidation
import java.time.Instant
import java.util.UUID

object TenantStatus {
    const val ONBOARDING = "onboarding"
    const val TRIALING = "trialing"
    const val ACTIVE = "active"
    const val PAST_DUE = "past_due"
    const val SUSPENDED = "suspended"
    const val CANCELED = "canceled"
    const val ARCHIVED = "archived"

    val all = setOf(ONBOARDING, TRIALING, ACTIVE, PAST_DUE, SUSPENDED, CANCELED, ARCHIVED)
}

object BranchStatus {
    const val ACTIVE = "active"
    const val SUSPENDED = "suspended"
    const val ARCHIVED = "archived"

    val all = setOf(ACTIVE, SUSPENDED, ARCHIVED)
}

data class TenantRecord(
    override val id: UUID,
    override val slug: String,
    override val legalName: String,
    override val displayName: String,
    override val status: String,
    override val version: Long = 0,
) : Tenant {
    init {
        DomainValidation.requireSlug(slug)
        DomainValidation.requireNotBlank(legalName, "legalName")
        DomainValidation.requireNotBlank(displayName, "displayName")
        DomainValidation.requireOneOf(status, TenantStatus.all, "status")
        require(version >= 0) { "version cannot be negative." }
    }
}

data class BranchRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val name: String,
    override val timezone: String,
    override val status: String,
    override val createdAt: Instant,
    override val updatedAt: Instant,
    override val createdBy: UUID?,
    override val version: Long = 0,
) : Branch {
    init {
        DomainValidation.requireNotBlank(name, "name")
        DomainValidation.requireNotBlank(timezone, "timezone")
        DomainValidation.requireOneOf(status, BranchStatus.all, "status")
        require(!updatedAt.isBefore(createdAt)) { "updatedAt cannot be before createdAt." }
        require(version >= 0) { "version cannot be negative." }
    }
}

data class TenantSettingsRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val countryCode: String,
    override val currencyCode: String,
    override val defaultTimezone: String,
    override val version: Long = 0,
) : TenantSettings {
    init {
        DomainValidation.requireNotBlank(countryCode, "countryCode")
        DomainValidation.requireNotBlank(currencyCode, "currencyCode")
        DomainValidation.requireNotBlank(defaultTimezone, "defaultTimezone")
        require(countryCode.length == 2) { "countryCode must use ISO-3166 alpha-2 format." }
        require(currencyCode.length == 3) { "currencyCode must use ISO-4217 format." }
        require(version >= 0) { "version cannot be negative." }
    }
}

data class BranchPolicyRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val branchId: UUID,
    override val policyName: String,
    override val policyValue: String,
    override val version: Long = 0,
) : BranchPolicy {
    init {
        DomainValidation.requireNotBlank(policyName, "policyName")
        DomainValidation.requireNotBlank(policyValue, "policyValue")
        require(version >= 0) { "version cannot be negative." }
    }
}
