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

package com.tkspa.platform.analytics.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.TenantScoped
import java.time.Instant

interface ForecastSignal :
    Identified,
    TenantScoped {
    val signalType: String
    val score: Double
    val generatedAt: Instant
}

interface AnomalySignal :
    Identified,
    TenantScoped {
    val signalType: String
    val severity: String
    val explanation: String
}
