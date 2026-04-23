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

import com.tkspa.platform.platform.application.ProvisionTenantCommand
import java.util.UUID

data class HttpProvisionTenantCommand(
    override val idempotencyKey: String,
    override val slug: String,
    override val legalName: String,
    override val displayName: String,
    override val ownerEmail: String,
    override val ownerDisplayName: String,
    override val defaultBranchName: String,
    override val countryCode: String,
    override val currencyCode: String,
    override val defaultTimezone: String,
    override val trialPlanCode: String,
    override val actorId: UUID?,
    override val actorType: String,
    override val sourceIp: String?,
    override val userAgent: String?,
) : ProvisionTenantCommand
