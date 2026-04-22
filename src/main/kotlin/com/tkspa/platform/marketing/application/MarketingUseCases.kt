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

package com.tkspa.platform.marketing.application

import com.tkspa.platform.marketing.domain.Campaign
import java.time.Instant
import java.util.UUID

interface CampaignUseCase {
    fun createCampaign(command: CreateCampaignCommand): Campaign

    fun triggerCampaign(command: TriggerCampaignCommand)
}

interface CreateCampaignCommand {
    val tenantId: UUID
    val name: String
    val campaignType: String
    val audienceSegment: String?
    val startsAt: Instant?
    val endsAt: Instant?
    val actorId: UUID
}

interface TriggerCampaignCommand {
    val tenantId: UUID
    val campaignId: UUID
    val actorId: UUID?
}
