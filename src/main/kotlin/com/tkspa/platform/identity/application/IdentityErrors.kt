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

package com.tkspa.platform.identity.application

import java.util.UUID

sealed class IdentityException(
    val code: String,
    override val message: String,
) : RuntimeException(message)

class IdentityTenantNotFoundException(
    tenantId: UUID,
) : IdentityException(
        code = "identity_tenant_not_found",
        message = "Tenant '$tenantId' was not found.",
    )

class IdentityUserNotFoundException(
    userId: UUID,
) : IdentityException(
        code = "identity_user_not_found",
        message = "User '$userId' was not found.",
    )

class IdentityRoleNotFoundException(
    roleCode: String,
    tenantId: UUID,
) : IdentityException(
        code = "identity_role_not_found",
        message = "Role '$roleCode' was not found for tenant '$tenantId'.",
    )

class IdentityBranchNotFoundException(
    branchId: UUID,
    tenantId: UUID,
) : IdentityException(
        code = "identity_branch_not_found",
        message = "Branch '$branchId' was not found for tenant '$tenantId'.",
    )
