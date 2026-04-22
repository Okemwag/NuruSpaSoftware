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

package com.tkspa.platform.featureflag.application

import java.util.UUID

interface FeatureFlagEvaluationUseCase {
    fun isEnabled(query: FeatureFlagQuery): Boolean
}

interface FeatureFlagAdministrationUseCase {
    fun setTenantOverride(command: SetTenantFeatureOverrideCommand)

    fun setGlobalFlag(command: SetGlobalFeatureFlagCommand)
}

interface FeatureFlagQuery {
    val tenantId: UUID?
    val branchId: UUID?
    val actorId: UUID?
    val featureCode: String
}

interface SetTenantFeatureOverrideCommand {
    val tenantId: UUID
    val featureCode: String
    val enabled: Boolean
    val reason: String
    val actorId: UUID
}

interface SetGlobalFeatureFlagCommand {
    val featureCode: String
    val enabled: Boolean
    val reason: String
    val actorId: UUID
}
