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

package com.tkspa.platform.common.application

import com.tkspa.platform.common.domain.OutboxMessageRecord
import com.tkspa.platform.common.domain.OutboxRepository
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Value
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.Instant
import kotlin.math.min

@Service
class OutboxPublisher(
    private val outboxRepository: OutboxRepository,
    private val rabbitTemplate: RabbitTemplate,
    @Value("\${tkspa.outbox.exchange:tkspa.domain-events}")
    private val exchange: String,
) {
    @Scheduled(fixedDelayString = "\${tkspa.outbox.publish-delay-ms:5000}")
    fun publishPending() {
        val now = Instant.now()
        outboxRepository.findPending(limit = 50, now = now).forEach { message ->
            publish(message, now)
        }
    }

    private fun publish(
        message: OutboxMessageRecord,
        now: Instant,
    ) {
        try {
            rabbitTemplate.convertAndSend(exchange, message.eventType, message.payload) { amqpMessage ->
                amqpMessage.messageProperties.setMessageId(message.id.toString())
                amqpMessage.messageProperties.setType(message.eventType)
                amqpMessage.messageProperties.headers["aggregate_type"] = message.aggregateType
                amqpMessage.messageProperties.headers["aggregate_id"] = message.aggregateId.toString()
                amqpMessage.messageProperties.headers["event_version"] = message.eventVersion
                amqpMessage
            }
            outboxRepository.markPublished(message.id, now)
        } catch (_: Exception) {
            outboxRepository.markFailed(message.id, now.plus(retryDelay(message.attempts)))
        }
    }

    private fun retryDelay(attempts: Int): Duration {
        val seconds = min(300L, 5L * (attempts + 1))
        return Duration.ofSeconds(seconds)
    }
}
