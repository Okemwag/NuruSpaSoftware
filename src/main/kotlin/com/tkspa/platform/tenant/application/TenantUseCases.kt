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

package com.tkspa.platform.tenant.application

import com.tkspa.platform.tenant.domain.Branch
import com.tkspa.platform.tenant.domain.TenantSettings
import java.util.UUID

interface BranchManagementUseCase {
    fun createBranch(command: CreateBranchCommand): Branch

    fun suspendBranch(command: SuspendBranchCommand): Branch
}

interface TenantSettingsUseCase {
    fun configureTenant(command: ConfigureTenantCommand): TenantSettings
}

interface CreateBranchCommand {
    val tenantId: UUID
    val name: String
    val timezone: String
    val actorId: UUID
}

interface SuspendBranchCommand {
    val tenantId: UUID
    val branchId: UUID
    val reason: String
    val actorId: UUID
}

interface ConfigureTenantCommand {
    val tenantId: UUID
    val countryCode: String
    val currencyCode: String
    val defaultTimezone: String
    val actorId: UUID
}
