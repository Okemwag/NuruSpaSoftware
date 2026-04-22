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

package com.tkspa.platform.analytics.application

import java.util.UUID

interface AnalyticsSignalUseCase {
    fun computeSignals(command: ComputeSignalsCommand)
}

interface ComputeSignalsCommand {
    val tenantId: UUID
    val signalType: String
}
