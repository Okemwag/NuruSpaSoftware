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

package com.tkspa.platform.common.tenant

import java.util.UUID

data class TenantContext(
    val host: String,
    val tenantId: UUID?,
    val tenantSlug: String?,
    val domainStatus: String?,
    val tenantStatus: String?,
    val resolutionState: String?,
)
