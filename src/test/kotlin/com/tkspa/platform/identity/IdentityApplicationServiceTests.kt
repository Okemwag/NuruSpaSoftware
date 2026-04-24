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

package com.tkspa.platform.identity

import com.tkspa.platform.identity.application.AssignRoleCommand
import com.tkspa.platform.identity.application.CreateUserCommand
import com.tkspa.platform.identity.application.IdentityApplicationService
import com.tkspa.platform.identity.application.IdentityBranchNotFoundException
import com.tkspa.platform.identity.application.IdentityRoleNotFoundException
import com.tkspa.platform.identity.application.IdentityTenantNotFoundException
import com.tkspa.platform.identity.application.IdentityUserNotFoundException
import com.tkspa.platform.identity.application.SeedTenantRolesCommand
import com.tkspa.platform.identity.domain.RoleRecord
import com.tkspa.platform.identity.domain.RoleRepository
import com.tkspa.platform.identity.domain.UserAccountRecord
import com.tkspa.platform.identity.domain.UserAccountRepository
import com.tkspa.platform.identity.domain.UserRoleAssignmentRecord
import com.tkspa.platform.identity.domain.UserRoleAssignmentRepository
import com.tkspa.platform.tenant.domain.BranchRecord
import com.tkspa.platform.tenant.domain.BranchRepository
import com.tkspa.platform.tenant.domain.BranchStatus
import com.tkspa.platform.tenant.domain.TenantRecord
import com.tkspa.platform.tenant.domain.TenantRepository
import com.tkspa.platform.tenant.domain.TenantSettingsRecord
import com.tkspa.platform.tenant.domain.TenantSettingsRepository
import com.tkspa.platform.tenant.domain.TenantStatus
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

class IdentityApplicationServiceTests {
    private val tenantId = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa")
    private val branchId = UUID.fromString("bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb")
    private val userId = UUID.fromString("cccccccc-cccc-4ccc-8ccc-cccccccccccc")
    private val roleId = UUID.fromString("dddddddd-dddd-4ddd-8ddd-dddddddddddd")

    @Test
    fun `seeding tenant roles requires an existing tenant`() {
        val service = service()

        assertFailsWith<IdentityTenantNotFoundException> {
            service.seedTenantRoles(TestSeedTenantRolesCommand(tenantId))
        }
    }

    @Test
    fun `assigning a role requires an existing user`() {
        val service =
            service(
                tenants = mutableMapOf(tenantId to tenant()),
                roles = mutableMapOf(roleId to role()),
            )

        assertFailsWith<IdentityUserNotFoundException> {
            service.assignRole(assignCommand())
        }
    }

    @Test
    fun `assigning a role requires an existing tenant role`() {
        val service =
            service(
                tenants = mutableMapOf(tenantId to tenant()),
                users = mutableMapOf(userId to user()),
            )

        assertFailsWith<IdentityRoleNotFoundException> {
            service.assignRole(assignCommand())
        }
    }

    @Test
    fun `branch-scoped role assignment requires branch to belong to tenant`() {
        val service =
            service(
                tenants = mutableMapOf(tenantId to tenant()),
                users = mutableMapOf(userId to user()),
                roles = mutableMapOf(roleId to role()),
            )

        assertFailsWith<IdentityBranchNotFoundException> {
            service.assignRole(assignCommand(branchId = branchId))
        }
    }

    @Test
    fun `duplicate active role assignment is idempotent`() {
        val existing =
            UserRoleAssignmentRecord(
                id = UUID.fromString("eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee"),
                tenantId = tenantId,
                userId = userId,
                roleId = roleId,
                branchId = branchId,
                effectiveFrom = Instant.parse("2026-01-01T00:00:00Z"),
                effectiveTo = null,
            )
        val assignments = FakeUserRoleAssignmentRepository(mutableListOf(existing))
        val service =
            service(
                tenants = mutableMapOf(tenantId to tenant()),
                branches = mutableMapOf(branchId to branch()),
                users = mutableMapOf(userId to user()),
                roles = mutableMapOf(roleId to role()),
                assignments = assignments,
            )

        val actual = service.assignRole(assignCommand(branchId = branchId))

        assertSame(existing, actual)
        assertEquals(0, assignments.saveCount)
    }

    private fun service(
        tenants: MutableMap<UUID, TenantRecord> = mutableMapOf(),
        branches: MutableMap<UUID, BranchRecord> = mutableMapOf(),
        users: MutableMap<UUID, UserAccountRecord> = mutableMapOf(),
        roles: MutableMap<UUID, RoleRecord> = mutableMapOf(),
        assignments: FakeUserRoleAssignmentRepository = FakeUserRoleAssignmentRepository(),
    ): IdentityApplicationService =
        IdentityApplicationService(
            userAccountRepository = FakeUserAccountRepository(users),
            roleRepository = FakeRoleRepository(roles),
            userRoleAssignmentRepository = assignments,
            tenantRepository = FakeTenantRepository(tenants),
            branchRepository = FakeBranchRepository(branches),
        )

    private fun tenant(): TenantRecord =
        TenantRecord(
            id = tenantId,
            slug = "glowspa",
            legalName = "Glow Spa Ltd",
            displayName = "Glow Spa",
            status = TenantStatus.TRIALING,
        )

    private fun branch(): BranchRecord =
        BranchRecord(
            id = branchId,
            tenantId = tenantId,
            name = "Westlands",
            timezone = "Africa/Nairobi",
            status = BranchStatus.ACTIVE,
            createdAt = Instant.parse("2026-01-01T00:00:00Z"),
            updatedAt = Instant.parse("2026-01-01T00:00:00Z"),
            createdBy = null,
        )

    private fun user(): UserAccountRecord =
        UserAccountRecord(
            id = userId,
            email = "owner@glowspa.co.ke",
            phoneNumber = "+254712345678",
            displayName = "Glow Owner",
            identityProviderSubject = null,
            status = "invited",
        )

    private fun role(): RoleRecord =
        RoleRecord(
            id = roleId,
            tenantId = tenantId,
            code = "owner",
            name = "Owner",
        )

    private fun assignCommand(branchId: UUID? = null): AssignRoleCommand =
        object : AssignRoleCommand {
            override val tenantId = this@IdentityApplicationServiceTests.tenantId
            override val userId = this@IdentityApplicationServiceTests.userId
            override val roleCode = "owner"
            override val branchId = branchId
            override val actorId = this@IdentityApplicationServiceTests.userId
        }

    private data class TestSeedTenantRolesCommand(
        override val tenantId: UUID,
    ) : SeedTenantRolesCommand

    private data class TestCreateUserCommand(
        override val email: String,
        override val phoneNumber: String?,
        override val displayName: String,
        override val identityProviderSubject: String?,
    ) : CreateUserCommand

    private class FakeTenantRepository(
        private val tenants: MutableMap<UUID, TenantRecord>,
    ) : TenantRepository {
        override fun save(tenant: TenantRecord): TenantRecord {
            tenants[tenant.id] = tenant
            return tenant
        }

        override fun findById(id: UUID): TenantRecord? = tenants[id]

        override fun findBySlug(slug: String): TenantRecord? = tenants.values.firstOrNull { it.slug == slug }
    }

    private class FakeBranchRepository(
        private val branches: MutableMap<UUID, BranchRecord>,
    ) : BranchRepository {
        override fun save(branch: BranchRecord): BranchRecord {
            branches[branch.id] = branch
            return branch
        }

        override fun findById(
            tenantId: UUID,
            id: UUID,
        ): BranchRecord? = branches[id]?.takeIf { it.tenantId == tenantId }

        override fun findByTenantId(tenantId: UUID): List<BranchRecord> = branches.values.filter { it.tenantId == tenantId }
    }

    private class FakeUserAccountRepository(
        private val users: MutableMap<UUID, UserAccountRecord>,
    ) : UserAccountRepository {
        override fun save(user: UserAccountRecord): UserAccountRecord {
            users[user.id] = user
            return user
        }

        override fun findById(id: UUID): UserAccountRecord? = users[id]

        override fun findByEmail(email: String): UserAccountRecord? = users.values.firstOrNull { it.email == email.lowercase() }
    }

    private class FakeRoleRepository(
        private val roles: MutableMap<UUID, RoleRecord>,
    ) : RoleRepository {
        override fun save(role: RoleRecord): RoleRecord {
            roles[role.id] = role
            return role
        }

        override fun findById(
            tenantId: UUID,
            id: UUID,
        ): RoleRecord? = roles[id]?.takeIf { it.tenantId == tenantId }

        override fun findByTenantIdAndCode(
            tenantId: UUID,
            code: String,
        ): RoleRecord? = roles.values.firstOrNull { it.tenantId == tenantId && it.code == code }

        override fun findByTenantId(tenantId: UUID): List<RoleRecord> = roles.values.filter { it.tenantId == tenantId }
    }

    private class FakeUserRoleAssignmentRepository(
        private val assignments: MutableList<UserRoleAssignmentRecord> = mutableListOf(),
    ) : UserRoleAssignmentRepository {
        var saveCount = 0

        override fun save(assignment: UserRoleAssignmentRecord): UserRoleAssignmentRecord {
            saveCount += 1
            assignments.add(assignment)
            return assignment
        }

        override fun findActive(
            tenantId: UUID,
            userId: UUID,
            roleId: UUID,
            branchId: UUID?,
        ): UserRoleAssignmentRecord? =
            assignments.firstOrNull {
                it.tenantId == tenantId &&
                    it.userId == userId &&
                    it.roleId == roleId &&
                    it.branchId == branchId &&
                    it.effectiveTo == null
            }

        override fun findActiveByUser(
            tenantId: UUID,
            userId: UUID,
        ): List<UserRoleAssignmentRecord> =
            assignments.filter {
                it.tenantId == tenantId &&
                    it.userId == userId &&
                    it.effectiveTo == null
            }
    }

    private class UnusedTenantSettingsRepository : TenantSettingsRepository {
        override fun save(settings: TenantSettingsRecord): TenantSettingsRecord = settings

        override fun findByTenantId(tenantId: UUID): TenantSettingsRecord? = null
    }
}
