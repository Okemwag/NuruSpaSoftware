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

import com.tkspa.platform.identity.domain.UserRoleAssignment
import com.tkspa.platform.identity.domain.Role
import com.tkspa.platform.identity.domain.UserAccount
import java.util.UUID

interface UserAccountManagementUseCase {
    fun createUser(command: CreateUserCommand): UserAccount

    fun findByEmail(email: String): UserAccount?
}

interface RoleManagementUseCase {
    fun seedTenantRoles(command: SeedTenantRolesCommand): List<Role>

    fun listRoles(tenantId: UUID): List<Role>
}

interface AccessManagementUseCase {
    fun assignRole(command: AssignRoleCommand): UserRoleAssignment

    fun revokeRole(command: RevokeRoleCommand)

    fun listUserAssignments(query: UserAssignmentsQuery): List<UserRoleAssignment>
}

interface AuthorizationPolicy {
    fun canPerform(command: AuthorizationCheck): Boolean
}

interface AssignRoleCommand {
    val tenantId: UUID
    val userId: UUID
    val roleCode: String
    val branchId: UUID?
    val actorId: UUID
}

interface CreateUserCommand {
    val email: String
    val phoneNumber: String?
    val displayName: String
    val identityProviderSubject: String?
}

interface SeedTenantRolesCommand {
    val tenantId: UUID
}

interface UserAssignmentsQuery {
    val tenantId: UUID
    val userId: UUID
}

interface RevokeRoleCommand {
    val tenantId: UUID
    val assignmentId: UUID
    val reason: String
    val actorId: UUID
}

interface AuthorizationCheck {
    val tenantId: UUID
    val branchId: UUID?
    val actorId: UUID
    val permission: String
}
