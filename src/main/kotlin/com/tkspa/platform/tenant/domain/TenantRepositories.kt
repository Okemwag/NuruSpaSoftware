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

package com.tkspa.platform.tenant.domain

import java.util.UUID

interface TenantRepository {
    fun save(tenant: TenantRecord): TenantRecord

    fun findById(id: UUID): TenantRecord?

    fun findBySlug(slug: String): TenantRecord?
}

interface BranchRepository {
    fun save(branch: BranchRecord): BranchRecord

    fun findById(
        tenantId: UUID,
        id: UUID,
    ): BranchRecord?

    fun findByTenantId(tenantId: UUID): List<BranchRecord>
}

interface TenantSettingsRepository {
    fun save(settings: TenantSettingsRecord): TenantSettingsRecord

    fun findByTenantId(tenantId: UUID): TenantSettingsRecord?
}

