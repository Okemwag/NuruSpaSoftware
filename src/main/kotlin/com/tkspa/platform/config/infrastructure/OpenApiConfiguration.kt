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

package com.tkspa.platform.config.infrastructure

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.License
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfiguration {
    @Bean
    fun tkSpaOpenApi(): OpenAPI =
        OpenAPI()
            .info(
                Info()
                    .title("TK Spa Platform API")
                    .version("v1")
                    .description("APIs for tenant provisioning and Beauty/Spa SaaS platform operations.")
                    .license(License().name("Proprietary and Confidential")),
            )
}
