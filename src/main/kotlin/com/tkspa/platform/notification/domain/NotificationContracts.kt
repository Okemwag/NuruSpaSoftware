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

package com.tkspa.platform.notification.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.util.UUID

interface NotificationRequest :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val recipient: String
    val channel: String
    val templateCode: String
    val dedupeKey: String
}

interface NotificationTemplate :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val code: String
    val channel: String
    val version: Int
    val body: String
}

interface DeliveryAttempt :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val notificationRequestId: UUID
    val provider: String
    val providerReference: String?
    val errorMessage: String?
}
