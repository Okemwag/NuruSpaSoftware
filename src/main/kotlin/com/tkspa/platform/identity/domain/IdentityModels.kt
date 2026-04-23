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

package com.tkspa.platform.identity.domain

import com.tkspa.platform.common.domain.DomainValidation
import java.time.Instant
import java.util.UUID

object UserAccountStatus {
    const val INVITED = "invited"
    const val ACTIVE = "active"
    const val SUSPENDED = "suspended"
    const val ARCHIVED = "archived"

    val all = setOf(INVITED, ACTIVE, SUSPENDED, ARCHIVED)
}

data class UserAccountRecord(
    override val id: UUID,
    override val email: String,
    override val phoneNumber: String?,
    override val displayName: String,
    override val identityProviderSubject: String?,
    override val status: String,
) : UserAccount {
    init {
        DomainValidation.requireNotBlank(email, "email")
        DomainValidation.requireNotBlank(displayName, "displayName")
        DomainValidation.requireOneOf(status, UserAccountStatus.all, "status")
        require(email == email.lowercase()) { "email must be lowercase." }
        require("@" in email) { "email must contain @." }
    }
}

data class RoleRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val code: String,
    override val name: String,
) : Role {
    init {
        DomainValidation.requireSlug(code, "code")
        DomainValidation.requireNotBlank(name, "name")
    }
}

data class UserRoleAssignmentRecord(
    override val id: UUID,
    override val tenantId: UUID,
    override val userId: UUID,
    override val roleId: UUID,
    override val branchId: UUID?,
    override val effectiveFrom: Instant,
    override val effectiveTo: Instant?,
) : UserRoleAssignment {
    init {
        effectiveTo?.let {
            require(it.isAfter(effectiveFrom)) { "effectiveTo must be after effectiveFrom." }
        }
    }
}
