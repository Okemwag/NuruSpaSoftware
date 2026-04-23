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

package com.tkspa.platform.identity.infrastructure

import com.tkspa.platform.identity.domain.RoleRecord
import com.tkspa.platform.identity.domain.RoleRepository
import com.tkspa.platform.identity.domain.UserAccountRecord
import com.tkspa.platform.identity.domain.UserAccountRepository
import com.tkspa.platform.identity.domain.UserRoleAssignmentRecord
import com.tkspa.platform.identity.domain.UserRoleAssignmentRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.util.UUID

@Repository
class JdbcUserAccountRepository(
    private val jdbcTemplate: JdbcTemplate,
) : UserAccountRepository {
    override fun save(user: UserAccountRecord): UserAccountRecord {
        jdbcTemplate.update(
            """
            INSERT INTO identity_user_accounts (
                id, email, phone_number, display_name, identity_provider_subject, status
            )
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (email) DO UPDATE SET
                display_name = EXCLUDED.display_name,
                phone_number = COALESCE(identity_user_accounts.phone_number, EXCLUDED.phone_number),
                identity_provider_subject = COALESCE(
                    identity_user_accounts.identity_provider_subject,
                    EXCLUDED.identity_provider_subject
                ),
                updated_at = now(),
                version = identity_user_accounts.version + 1
            """.trimIndent(),
            user.id,
            user.email,
            user.phoneNumber,
            user.displayName,
            user.identityProviderSubject,
            user.status,
        )
        return findByEmail(user.email) ?: user
    }

    override fun findById(id: UUID): UserAccountRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM identity_user_accounts WHERE id = ?",
                { rs, _ -> rs.toUserAccountRecord() },
                id,
            ).firstOrNull()

    override fun findByEmail(email: String): UserAccountRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM identity_user_accounts WHERE email = lower(?)",
                { rs, _ -> rs.toUserAccountRecord() },
                email,
            ).firstOrNull()

    private fun ResultSet.toUserAccountRecord(): UserAccountRecord =
        UserAccountRecord(
            id = getObject("id", UUID::class.java),
            email = getString("email"),
            phoneNumber = getString("phone_number"),
            displayName = getString("display_name"),
            identityProviderSubject = getString("identity_provider_subject"),
            status = getString("status"),
        )
}

@Repository
class JdbcRoleRepository(
    private val jdbcTemplate: JdbcTemplate,
) : RoleRepository {
    override fun save(role: RoleRecord): RoleRecord {
        jdbcTemplate.update(
            """
            INSERT INTO identity_roles (id, tenant_id, code, name)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (tenant_id, code) DO UPDATE SET
                name = EXCLUDED.name,
                updated_at = now(),
                version = identity_roles.version + 1
            """.trimIndent(),
            role.id,
            role.tenantId,
            role.code,
            role.name,
        )
        return findByTenantIdAndCode(role.tenantId, role.code) ?: role
    }

    override fun findById(
        tenantId: UUID,
        id: UUID,
    ): RoleRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM identity_roles WHERE tenant_id = ? AND id = ?",
                { rs, _ -> rs.toRoleRecord() },
                tenantId,
                id,
            ).firstOrNull()

    override fun findByTenantIdAndCode(
        tenantId: UUID,
        code: String,
    ): RoleRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM identity_roles WHERE tenant_id = ? AND code = ?",
                { rs, _ -> rs.toRoleRecord() },
                tenantId,
                code,
            ).firstOrNull()

    override fun findByTenantId(tenantId: UUID): List<RoleRecord> =
        jdbcTemplate.query(
            "SELECT * FROM identity_roles WHERE tenant_id = ? ORDER BY code",
            { rs, _ -> rs.toRoleRecord() },
            tenantId,
        )

    private fun ResultSet.toRoleRecord(): RoleRecord =
        RoleRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            code = getString("code"),
            name = getString("name"),
        )
}

@Repository
class JdbcUserRoleAssignmentRepository(
    private val jdbcTemplate: JdbcTemplate,
) : UserRoleAssignmentRepository {
    override fun save(assignment: UserRoleAssignmentRecord): UserRoleAssignmentRecord {
        jdbcTemplate.update(
            """
            INSERT INTO identity_user_role_assignments (
                id, tenant_id, user_id, role_id, branch_id, effective_from, effective_to
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (
                tenant_id,
                user_id,
                role_id,
                COALESCE(branch_id, '00000000-0000-0000-0000-000000000000'::uuid)
            )
            WHERE effective_to IS NULL
            DO UPDATE SET
                effective_to = EXCLUDED.effective_to,
                updated_at = now(),
                version = identity_user_role_assignments.version + 1
            """.trimIndent(),
            assignment.id,
            assignment.tenantId,
            assignment.userId,
            assignment.roleId,
            assignment.branchId,
            Timestamp.from(assignment.effectiveFrom),
            assignment.effectiveTo?.let(Timestamp::from),
        )
        return findActive(assignment.tenantId, assignment.userId, assignment.roleId, assignment.branchId) ?: assignment
    }

    override fun findActive(
        tenantId: UUID,
        userId: UUID,
        roleId: UUID,
        branchId: UUID?,
    ): UserRoleAssignmentRecord? =
        jdbcTemplate
            .query(
                """
                SELECT *
                FROM identity_user_role_assignments
                WHERE tenant_id = ?
                  AND user_id = ?
                  AND role_id = ?
                  AND branch_id IS NOT DISTINCT FROM ?
                  AND effective_to IS NULL
                """.trimIndent(),
                { rs, _ -> rs.toUserRoleAssignmentRecord() },
                tenantId,
                userId,
                roleId,
                branchId,
            ).firstOrNull()

    override fun findActiveByUser(
        tenantId: UUID,
        userId: UUID,
    ): List<UserRoleAssignmentRecord> =
        jdbcTemplate.query(
            """
            SELECT *
            FROM identity_user_role_assignments
            WHERE tenant_id = ?
              AND user_id = ?
              AND effective_to IS NULL
            ORDER BY effective_from DESC
            """.trimIndent(),
            { rs, _ -> rs.toUserRoleAssignmentRecord() },
            tenantId,
            userId,
        )

    private fun ResultSet.toUserRoleAssignmentRecord(): UserRoleAssignmentRecord =
        UserRoleAssignmentRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            userId = getObject("user_id", UUID::class.java),
            roleId = getObject("role_id", UUID::class.java),
            branchId = getObject("branch_id", UUID::class.java),
            effectiveFrom = getTimestamp("effective_from").toInstant(),
            effectiveTo = getTimestamp("effective_to")?.toInstant(),
        )
}
