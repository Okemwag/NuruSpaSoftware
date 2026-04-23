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

import java.util.UUID

interface UserAccountRepository {
    fun save(user: UserAccountRecord): UserAccountRecord

    fun findById(id: UUID): UserAccountRecord?

    fun findByEmail(email: String): UserAccountRecord?
}

interface RoleRepository {
    fun save(role: RoleRecord): RoleRecord

    fun findById(
        tenantId: UUID,
        id: UUID,
    ): RoleRecord?

    fun findByTenantIdAndCode(
        tenantId: UUID,
        code: String,
    ): RoleRecord?

    fun findByTenantId(tenantId: UUID): List<RoleRecord>
}

interface UserRoleAssignmentRepository {
    fun save(assignment: UserRoleAssignmentRecord): UserRoleAssignmentRecord

    fun findActive(
        tenantId: UUID,
        userId: UUID,
        roleId: UUID,
        branchId: UUID?,
    ): UserRoleAssignmentRecord?

    fun findActiveByUser(
        tenantId: UUID,
        userId: UUID,
    ): List<UserRoleAssignmentRecord>
}
