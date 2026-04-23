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
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class TenantContextFilter(
    private val tenantDomainResolver: TenantDomainResolver,
    @Value("\${tkspa.platform.base-domain:tkspa.com}")
    private val baseDomain: String,
) : OncePerRequestFilter() {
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
            filterChain.doFilter(request, response)
        } finally {
            TenantContextHolder.clear()
        }
    }
}
