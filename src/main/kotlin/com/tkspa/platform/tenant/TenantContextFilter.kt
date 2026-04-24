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

package com.tkspa.platform.tenant

import com.tkspa.platform.common.tenant.TenantContext
import com.tkspa.platform.common.tenant.TenantContextHolder
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import tools.jackson.databind.ObjectMapper

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class TenantContextFilter(
    private val tenantDomainResolver: TenantDomainResolver,
    private val objectMapper: ObjectMapper = ObjectMapper(),
    @Value("\${tkspa.platform.base-domain:tkspa.com}")
    private val baseDomain: String,
) : OncePerRequestFilter() {
    private val publicPaths =
        setOf(
            "/api/v1/platform/status",
            "/api/v1/platform/tenants",
            "/api/v1/tenant-resolution",
            "/actuator/health",
            "/swagger-ui.html",
            "/v3/api-docs",
        )

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val host = request.getHeader("Host").orEmpty()
        val resolution = tenantDomainResolver.resolve(host, baseDomain)

        TenantContextHolder.set(
            TenantContext(
                host = host,
                tenantId = resolution.tenantId,
                tenantSlug = resolution.tenantSlug,
                domainStatus = resolution.domainStatus,
                tenantStatus = resolution.tenantStatus,
                resolutionState = resolution.state.name,
            ),
        )

        try {
            if (resolution.shouldBlockTenantRequest() && !request.isPublicPath()) {
                writeBlockedTenantResponse(response, resolution)
                return
            }
            filterChain.doFilter(request, response)
        } finally {
            TenantContextHolder.clear()
        }
    }

    private fun HttpServletRequest.isPublicPath(): Boolean {
        val path = requestURI
        return path in publicPaths ||
            path.startsWith("/actuator/health/") ||
            path.startsWith("/swagger-ui/") ||
            path.startsWith("/v3/api-docs/")
    }

    private fun writeBlockedTenantResponse(
        response: HttpServletResponse,
        resolution: TenantResolution,
    ) {
        response.status = TenantResolutionErrorCatalog.httpStatus(resolution.state)
        response.contentType = "application/json"
        response.characterEncoding = Charsets.UTF_8.name()
        objectMapper.writeValue(
            response.writer,
            mapOf(
                "code" to TenantResolutionErrorCatalog.code(resolution.state),
                "message" to TenantResolutionErrorCatalog.message(resolution.state),
                "host" to resolution.host,
                "state" to resolution.state.name,
            ),
        )
    }
}
