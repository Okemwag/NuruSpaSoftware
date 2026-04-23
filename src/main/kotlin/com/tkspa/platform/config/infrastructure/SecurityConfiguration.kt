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

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
class SecurityConfiguration {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { csrf ->
                csrf.ignoringRequestMatchers("/api/v1/platform/tenants")
            }.authorizeHttpRequests { requests ->
                requests
                    .requestMatchers(
                        "/api/v1/platform/status",
                        "/api/v1/platform/tenants",
                        "/api/v1/tenant-resolution",
                        "/actuator/health",
                        "/actuator/health/**",
                        "/swagger-ui.html",
                        "/swagger-ui/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                    ).permitAll()
                    .anyRequest()
                    .authenticated()
            }.formLogin { formLogin ->
                formLogin.disable()
            }.httpBasic { httpBasic ->
                httpBasic.disable()
            }.oauth2Login { oauth2Login ->
                oauth2Login.disable()
            }.logout { logout ->
                logout.disable()
            }

        return http.build()
    }
}
