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

package com.tkspa.platform.common.infrastructure

import org.springframework.amqp.core.ExchangeBuilder
import org.springframework.amqp.core.TopicExchange
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OutboxRabbitConfiguration {
    @Bean
    fun domainEventsExchange(
        @Value("\${tkspa.outbox.exchange:tkspa.domain-events}") exchangeName: String,
    ): TopicExchange =
        ExchangeBuilder
            .topicExchange(exchangeName)
            .durable(true)
            .build()
}
