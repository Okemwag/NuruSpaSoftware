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

package com.tkspa.platform.integration.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped

interface IntegrationConnection :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val provider: String
    val countryCode: String?
    val configurationReference: String
}

interface WebhookSubscription :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val targetUrl: String
    val eventType: String
    val signingSecretReference: String
}
