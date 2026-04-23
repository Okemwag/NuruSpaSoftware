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

import com.tkspa.platform.identity.application.AccessManagementUseCase
import com.tkspa.platform.identity.application.RoleManagementUseCase
import com.tkspa.platform.identity.application.UserAccountManagementUseCase
import com.tkspa.platform.identity.domain.Role
import com.tkspa.platform.identity.domain.UserAccount
import com.tkspa.platform.identity.domain.UserRoleAssignment
import com.tkspa.platform.platform.adapter.ApiErrorResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Identity and RBAC", description = "User accounts, tenant roles, and branch-scoped role assignments.")
class IdentityController(
    private val userAccountManagementUseCase: UserAccountManagementUseCase,
    private val roleManagementUseCase: RoleManagementUseCase,
    private val accessManagementUseCase: AccessManagementUseCase,
) {
    @GetMapping("/identity/me")
    @Operation(
        summary = "Get current user",
        description =
            "Returns the authenticated principal and local user account when one can be matched by email. " +
                "Full OIDC/JWT resource-server mapping is still pending, so local development may return unauthenticated.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Current user context.",
                content = [Content(schema = Schema(implementation = CurrentUserResponse::class))],
            ),
        ],
    )
    fun me(authentication: Authentication?): CurrentUserResponse {
        val email = authentication?.name?.takeIf { it.isNotBlank() }
        val user = email?.let(userAccountManagementUseCase::findByEmail)
        return CurrentUserResponse(
            authenticated = authentication?.isAuthenticated == true,
            email = email,
            user = user?.toResponse(),
            assignments = emptyList(),
        )
    }

    @PostMapping("/identity/users")
    @Operation(
        summary = "Create or update a user account",
        description = "Creates an invited local user account. Email is normalized to lowercase and is unique.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "User account created or updated.",
                content = [Content(schema = Schema(implementation = UserAccountResponse::class))],
            ),
            ApiResponse(
                responseCode = "400",
                description = "Invalid user payload.",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
        ],
    )
    fun createUser(
        @RequestBody request: CreateUserRequest,
    ): ResponseEntity<UserAccountResponse> {
        val user =
            userAccountManagementUseCase.createUser(
                HttpCreateUserCommand(
                    email = request.email,
                    phoneNumber = request.phoneNumber,
                    displayName = request.displayName,
                    identityProviderSubject = request.identityProviderSubject,
                ),
            )
        return ResponseEntity.status(HttpStatus.CREATED).body(user.toResponse())
    }

    @PostMapping("/tenants/{tenantId}/identity/roles/seed")
    @Operation(
        summary = "Seed default tenant roles",
        description =
            "Creates or updates the default tenant RBAC roles: owner, branch-manager, receptionist, stylist, " +
                "inventory-manager, and finance-manager.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Default roles after seeding.",
                content = [Content(schema = Schema(implementation = RoleResponse::class))],
            ),
        ],
    )
    fun seedRoles(
        @Parameter(description = "Tenant id to seed roles for.")
        @PathVariable tenantId: UUID,
    ): List<RoleResponse> =
        roleManagementUseCase
            .seedTenantRoles(HttpSeedTenantRolesCommand(tenantId))
            .map { it.toResponse() }

    @GetMapping("/tenants/{tenantId}/identity/roles")
    @Operation(
        summary = "List tenant roles",
        description = "Lists all configured roles for one tenant.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Tenant roles.",
                content = [Content(schema = Schema(implementation = RoleResponse::class))],
            ),
        ],
    )
    fun listRoles(
        @Parameter(description = "Tenant id.")
        @PathVariable tenantId: UUID,
    ): List<RoleResponse> = roleManagementUseCase.listRoles(tenantId).map { it.toResponse() }

    @PostMapping("/tenants/{tenantId}/identity/role-assignments")
    @Operation(
        summary = "Assign a tenant role",
        description =
            "Assigns a role to a user within a tenant. The optional branchId constrains the assignment to a branch; " +
                "null branchId means tenant-wide scope.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Role assignment created.",
                content = [Content(schema = Schema(implementation = UserRoleAssignmentResponse::class))],
            ),
            ApiResponse(
                responseCode = "400",
                description = "Unknown user, unknown role, or invalid assignment payload.",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
        ],
    )
    fun assignRole(
        @Parameter(description = "Tenant id.")
        @PathVariable tenantId: UUID,
        @RequestBody request: AssignRoleRequest,
    ): ResponseEntity<UserRoleAssignmentResponse> {
        val assignment =
            accessManagementUseCase.assignRole(
                HttpAssignRoleCommand(
                    tenantId = tenantId,
                    userId = request.userId,
                    roleCode = request.roleCode,
                    branchId = request.branchId,
                    actorId = request.userId,
                ),
            )
        return ResponseEntity.status(HttpStatus.CREATED).body(assignment.toResponse())
    }

    @GetMapping("/tenants/{tenantId}/identity/users/{userId}/role-assignments")
    @Operation(
        summary = "List active role assignments for a user",
        description = "Lists active tenant role assignments for a specific user.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Active user role assignments.",
                content = [Content(schema = Schema(implementation = UserRoleAssignmentResponse::class))],
            ),
        ],
    )
    fun listUserAssignments(
        @Parameter(description = "Tenant id.")
        @PathVariable tenantId: UUID,
        @Parameter(description = "User account id.")
        @PathVariable userId: UUID,
    ): List<UserRoleAssignmentResponse> =
        accessManagementUseCase
            .listUserAssignments(HttpUserAssignmentsQuery(tenantId, userId))
            .map { it.toResponse() }

    private fun UserAccount.toResponse(): UserAccountResponse =
        UserAccountResponse(
            id = id,
            email = email,
            phoneNumber = phoneNumber,
            displayName = displayName,
            identityProviderSubject = identityProviderSubject,
            status = status,
        )

    private fun Role.toResponse(): RoleResponse =
        RoleResponse(
            id = id,
            tenantId = tenantId,
            code = code,
            name = name,
        )

    private fun UserRoleAssignment.toResponse(): UserRoleAssignmentResponse =
        UserRoleAssignmentResponse(
            id = id,
            tenantId = tenantId,
            userId = userId,
            roleId = roleId,
            branchId = branchId,
        )
}
