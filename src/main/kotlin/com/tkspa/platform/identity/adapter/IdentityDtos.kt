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

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "Payload for creating an invited user account.")
data class CreateUserRequest(
    @Schema(description = "Unique user email. Stored lowercase.", example = "manager@glowspa.co.ke", requiredMode = Schema.RequiredMode.REQUIRED)
    val email: String,
    @Schema(description = "Optional phone number in tenant-local or E.164 format.", example = "+254712345678")
    val phoneNumber: String? = null,
    @Schema(description = "Display name shown in staff/admin surfaces.", example = "Amina Otieno", requiredMode = Schema.RequiredMode.REQUIRED)
    val displayName: String,
    @Schema(description = "OIDC provider subject, when the account already exists in the identity provider.")
    val identityProviderSubject: String? = null,
)

@Schema(description = "Local user account.")
data class UserAccountResponse(
    @Schema(description = "User id.")
    val id: UUID,
    @Schema(description = "User email.", example = "manager@glowspa.co.ke")
    val email: String,
    @Schema(description = "User phone number.", example = "+254712345678")
    val phoneNumber: String?,
    @Schema(description = "User display name.", example = "Amina Otieno")
    val displayName: String,
    @Schema(description = "OIDC provider subject when linked.")
    val identityProviderSubject: String?,
    @Schema(description = "User account status.", example = "invited", allowableValues = ["invited", "active", "suspended", "archived"])
    val status: String,
)

@Schema(description = "Tenant RBAC role.")
data class RoleResponse(
    @Schema(description = "Role id.")
    val id: UUID,
    @Schema(description = "Tenant id.")
    val tenantId: UUID,
    @Schema(description = "Stable role code.", example = "branch-manager")
    val code: String,
    @Schema(description = "Human-readable role name.", example = "Branch Manager")
    val name: String,
)

@Schema(description = "Payload for assigning a tenant role to a user.")
data class AssignRoleRequest(
    @Schema(description = "User account id.", requiredMode = Schema.RequiredMode.REQUIRED)
    val userId: UUID,
    @Schema(description = "Tenant role code to assign.", example = "receptionist", requiredMode = Schema.RequiredMode.REQUIRED)
    val roleCode: String,
    @Schema(description = "Optional branch id for branch-scoped assignment. Omit for tenant-wide scope.")
    val branchId: UUID? = null,
)

@Schema(description = "Active user role assignment.")
data class UserRoleAssignmentResponse(
    @Schema(description = "Assignment id.")
    val id: UUID,
    @Schema(description = "Tenant id.")
    val tenantId: UUID,
    @Schema(description = "User account id.")
    val userId: UUID,
    @Schema(description = "Role id.")
    val roleId: UUID,
    @Schema(description = "Branch scope. Null means tenant-wide.")
    val branchId: UUID?,
)

@Schema(description = "Current authenticated user context.")
data class CurrentUserResponse(
    @Schema(description = "Whether the security context contains an authenticated principal.", example = "true")
    val authenticated: Boolean,
    @Schema(description = "Principal email/name from the security context.", example = "owner@tkspa.local")
    val email: String?,
    @Schema(description = "Matched local user account, if one exists.")
    val user: UserAccountResponse?,
    @Schema(description = "Current role assignments. Full JWT-to-tenant mapping is pending.")
    val assignments: List<UserRoleAssignmentResponse>,
)
