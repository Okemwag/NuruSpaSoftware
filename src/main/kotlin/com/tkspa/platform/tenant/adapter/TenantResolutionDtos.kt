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

package com.tkspa.platform.tenant.adapter

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "Result of resolving an HTTP Host header to tenant routing context.")
data class TenantResolutionResponse(
    @Schema(description = "Normalized host used for lookup.", example = "glowspa.tkspa.com")
    val host: String,
    @Schema(description = "Host category.", example = "TENANT", allowableValues = ["PLATFORM", "TENANT", "CUSTOM_DOMAIN", "UNKNOWN"])
    val kind: String,
    @Schema(
        description = "Resolution state used by frontend routing and state pages.",
        example = "ACTIVE",
        allowableValues = [
            "PLATFORM_HOST",
            "ACTIVE",
            "UNKNOWN_HOST",
            "DOMAIN_PENDING_VERIFICATION",
            "DOMAIN_VERIFIED_INACTIVE",
            "DOMAIN_SUSPENDED",
            "DOMAIN_ARCHIVED",
            "TENANT_SUSPENDED",
            "TENANT_ARCHIVED",
            "TENANT_INACTIVE",
        ],
    )
    val state: String,
    @Schema(description = "Resolved tenant id when the host maps to a tenant.")
    val tenantId: UUID?,
    @Schema(description = "Resolved tenant slug when available.", example = "glowspa")
    val tenantSlug: String?,
    @Schema(description = "Tenant lifecycle status when available.", example = "trialing")
    val tenantStatus: String?,
    @Schema(description = "Domain mapping status when available.", example = "active")
    val domainStatus: String?,
)
