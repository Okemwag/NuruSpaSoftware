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

package com.tkspa.platform.marketing.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.time.Instant
import java.util.UUID

interface Campaign :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val name: String
    val campaignType: String
    val audienceSegment: String?
    val startsAt: Instant?
    val endsAt: Instant?
}

interface PromoCode :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val code: String
    val discountType: String
    val usageLimit: Int?
}

interface CampaignTrigger :
    Identified,
    TenantScoped {
    val campaignId: UUID
    val triggerType: String
    val ruleExpression: String
}
