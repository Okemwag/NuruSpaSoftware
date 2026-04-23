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

package com.tkspa.platform.identity.adapter

import com.tkspa.platform.identity.application.AssignRoleCommand
import com.tkspa.platform.identity.application.CreateUserCommand
import com.tkspa.platform.identity.application.SeedTenantRolesCommand
import com.tkspa.platform.identity.application.UserAssignmentsQuery
import java.util.UUID

data class HttpCreateUserCommand(
    override val email: String,
    override val phoneNumber: String?,
    override val displayName: String,
    override val identityProviderSubject: String?,
) : CreateUserCommand

data class HttpSeedTenantRolesCommand(
    override val tenantId: UUID,
) : SeedTenantRolesCommand

data class HttpAssignRoleCommand(
    override val tenantId: UUID,
    override val userId: UUID,
    override val roleCode: String,
    override val branchId: UUID?,
    override val actorId: UUID,
) : AssignRoleCommand

data class HttpUserAssignmentsQuery(
    override val tenantId: UUID,
    override val userId: UUID,
) : UserAssignmentsQuery
