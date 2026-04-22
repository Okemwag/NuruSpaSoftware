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

package com.tkspa.platform.integration.application

import java.util.UUID

interface IntegrationConnectionUseCase {
    fun configureProvider(command: ConfigureProviderCommand)
}

interface WebhookDeliveryUseCase {
    fun deliverWebhook(command: DeliverWebhookCommand)
}

interface ConfigureProviderCommand {
    val tenantId: UUID
    val provider: String
    val countryCode: String?
    val actorId: UUID
}

interface DeliverWebhookCommand {
    val tenantId: UUID
    val eventType: String
    val payload: String
}
