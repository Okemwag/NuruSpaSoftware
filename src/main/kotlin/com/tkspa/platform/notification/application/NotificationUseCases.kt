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

package com.tkspa.platform.notification.application

import com.tkspa.platform.notification.domain.NotificationRequest
import java.util.UUID

interface NotificationUseCase {
    fun enqueueNotification(command: EnqueueNotificationCommand): NotificationRequest

    fun processPending(command: ProcessPendingNotificationsCommand)
}

interface EnqueueNotificationCommand {
    val tenantId: UUID
    val branchId: UUID?
    val recipient: String
    val channel: String
    val templateCode: String
    val dedupeKey: String
    val model: Map<String, String>
}

interface ProcessPendingNotificationsCommand {
    val batchSize: Int
}
