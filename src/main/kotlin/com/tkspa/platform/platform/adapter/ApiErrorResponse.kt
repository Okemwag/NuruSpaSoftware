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

@Schema(description = "Stable API error response for frontend handling.")
data class ApiErrorResponse(
    @Schema(
        description = "Machine-readable error code.",
        example = "tenant_slug_exists",
    )
    val code: String,
    @Schema(
        description = "Human-readable error message safe to display or log.",
        example = "Tenant slug 'glowspa' already exists.",
    )
    val message: String,
)
