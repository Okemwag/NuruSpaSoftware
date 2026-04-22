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

package com.tkspa.platform.featureflag.domain

import com.tkspa.platform.common.domain.Identified
import java.util.UUID

interface FeatureFlag : Identified {
    val code: String
    val description: String
    val enabledGlobally: Boolean
    val killSwitch: Boolean
}

interface TenantFeatureOverride : Identified {
    val tenantId: UUID
    val featureCode: String
    val enabled: Boolean
    val reason: String?
}
