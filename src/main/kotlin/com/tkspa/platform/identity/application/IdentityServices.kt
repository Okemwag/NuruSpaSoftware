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

import com.tkspa.platform.identity.domain.Role
import com.tkspa.platform.identity.domain.RoleRecord
import com.tkspa.platform.identity.domain.RoleRepository
import com.tkspa.platform.identity.domain.UserAccount
import com.tkspa.platform.identity.domain.UserAccountRecord
import com.tkspa.platform.identity.domain.UserAccountRepository
import com.tkspa.platform.identity.domain.UserAccountStatus
import com.tkspa.platform.identity.domain.UserRoleAssignment
import com.tkspa.platform.identity.domain.UserRoleAssignmentRecord
import com.tkspa.platform.identity.domain.UserRoleAssignmentRepository
import com.tkspa.platform.tenant.domain.BranchRepository
import com.tkspa.platform.tenant.domain.TenantRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class IdentityApplicationService(
    private val userAccountRepository: UserAccountRepository,
    private val roleRepository: RoleRepository,
    private val userRoleAssignmentRepository: UserRoleAssignmentRepository,
    private val tenantRepository: TenantRepository,
    private val branchRepository: BranchRepository,
) : UserAccountManagementUseCase,
    RoleManagementUseCase,
    AccessManagementUseCase {
    private val defaultTenantRoles =
        listOf(
            "owner" to "Owner",
            "branch-manager" to "Branch Manager",
            "receptionist" to "Receptionist",
            "stylist" to "Stylist",
            "inventory-manager" to "Inventory Manager",
            "finance-manager" to "Finance/Payroll Manager",
        )

    @Transactional
    override fun createUser(command: CreateUserCommand): UserAccount =
        userAccountRepository.save(
            UserAccountRecord(
                id = UUID.randomUUID(),
                email = command.email.trim().lowercase(),
                phoneNumber = command.phoneNumber?.trim()?.takeIf { it.isNotBlank() },
                displayName = command.displayName.trim(),
                identityProviderSubject = command.identityProviderSubject?.trim()?.takeIf { it.isNotBlank() },
                status = UserAccountStatus.INVITED,
            ),
        )

    override fun findByEmail(email: String): UserAccount? = userAccountRepository.findByEmail(email.trim().lowercase())

    @Transactional
    override fun seedTenantRoles(command: SeedTenantRolesCommand): List<Role> {
        tenantRepository.findById(command.tenantId) ?: throw IdentityTenantNotFoundException(command.tenantId)

        return defaultTenantRoles.map { (code, name) ->
            roleRepository.save(
                RoleRecord(
                    id = UUID.randomUUID(),
                    tenantId = command.tenantId,
                    code = code,
                    name = name,
                ),
            )
        }
    }

    override fun listRoles(tenantId: UUID): List<Role> = roleRepository.findByTenantId(tenantId)

    @Transactional
    override fun assignRole(command: AssignRoleCommand): UserRoleAssignment {
        tenantRepository.findById(command.tenantId) ?: throw IdentityTenantNotFoundException(command.tenantId)
        userAccountRepository.findById(command.userId) ?: throw IdentityUserNotFoundException(command.userId)
        val role =
            roleRepository.findByTenantIdAndCode(command.tenantId, command.roleCode)
                ?: throw IdentityRoleNotFoundException(command.roleCode, command.tenantId)

        command.branchId?.let { branchId ->
            branchRepository.findById(command.tenantId, branchId)
                ?: throw IdentityBranchNotFoundException(branchId, command.tenantId)
        }

        userRoleAssignmentRepository.findActive(command.tenantId, command.userId, role.id, command.branchId)?.let {
            return it
        }

        return userRoleAssignmentRepository.save(
            UserRoleAssignmentRecord(
                id = UUID.randomUUID(),
                tenantId = command.tenantId,
                userId = command.userId,
                roleId = role.id,
                branchId = command.branchId,
                effectiveFrom = Instant.now(),
                effectiveTo = null,
            ),
        )
    }

    override fun revokeRole(command: RevokeRoleCommand) {
        throw UnsupportedOperationException("Role revocation workflow is not implemented yet.")
    }

    override fun listUserAssignments(query: UserAssignmentsQuery): List<UserRoleAssignment> =
        userRoleAssignmentRepository.findActiveByUser(query.tenantId, query.userId)
}
