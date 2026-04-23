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

package com.tkspa.platform.platform.adapter

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "Tenant signup payload used by platform onboarding.")
data class TenantProvisioningRequest(
    @Schema(description = "Requested tenant subdomain slug under tkspa.com.", example = "glowspa", requiredMode = Schema.RequiredMode.REQUIRED)
    val slug: String,
    @Schema(description = "Registered business or legal name.", example = "Glow Spa Limited", requiredMode = Schema.RequiredMode.REQUIRED)
    val legalName: String,
    @Schema(description = "Customer-facing tenant display name.", example = "Glow Spa", requiredMode = Schema.RequiredMode.REQUIRED)
    val displayName: String,
    @Schema(description = "Owner email address for the first tenant user account.", example = "owner@glowspa.co.ke", requiredMode = Schema.RequiredMode.REQUIRED)
    val ownerEmail: String,
    @Schema(description = "Owner display name.", example = "Amina Otieno", requiredMode = Schema.RequiredMode.REQUIRED)
    val ownerDisplayName: String,
    @Schema(description = "Initial branch name. Defaults to displayName when omitted.", example = "Glow Spa Westlands")
    val defaultBranchName: String? = null,
    @Schema(description = "ISO-3166 alpha-2 country code. Defaults to KE.", example = "KE")
    val countryCode: String? = null,
    @Schema(description = "ISO-4217 currency code. Defaults to KES.", example = "KES")
    val currencyCode: String? = null,
    @Schema(description = "IANA timezone for the tenant and default branch.", example = "Africa/Nairobi")
    val defaultTimezone: String? = null,
    @Schema(description = "Subscription plan code to start on trial. Defaults to starter.", example = "starter")
    val trialPlanCode: String? = null,
)

@Schema(description = "Provisioned tenant bootstrap result.")
data class TenantProvisioningResponse(
    @Schema(description = "Tenant identifier.", example = "3f6f2f5d-1a85-4b71-b7de-fc04a1f0197f")
    val tenantId: UUID,
    @Schema(description = "Normalized tenant slug.", example = "glowspa")
    val slug: String,
    @Schema(description = "Tenant lifecycle status after provisioning.", example = "trialing")
    val status: String,
    @Schema(description = "Primary tenant platform host.", example = "glowspa.tkspa.com")
    val primaryHost: String,
    @Schema(description = "Default branch identifier.")
    val defaultBranchId: UUID,
    @Schema(description = "Tenant settings record identifier.")
    val settingsId: UUID,
    @Schema(description = "Tenant branding record identifier.")
    val brandingId: UUID,
    @Schema(description = "Current trial subscription identifier.")
    val subscriptionId: UUID,
    @Schema(description = "Initial owner user account identifier.")
    val ownerUserId: UUID,
)
