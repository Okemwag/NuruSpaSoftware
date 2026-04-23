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

package com.tkspa.platform.tenant.adapter

import com.tkspa.platform.tenant.TenantDomainResolver
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/tenant-resolution")
@Tag(name = "Tenant Resolution", description = "Resolve request hosts into platform, tenant, or custom-domain context.")
class TenantResolutionController(
    private val tenantDomainResolver: TenantDomainResolver,
    @Value("\${tkspa.platform.base-domain:tkspa.com}")
    private val baseDomain: String,
) {
    @GetMapping
    @Operation(
        summary = "Resolve current request host",
        description =
            "Inspects the HTTP Host header and reports whether it is a platform host, active tenant host, " +
                "custom domain, unknown host, or blocked tenant/domain state. Frontends can use this before " +
                "rendering tenant-branded entry pages.",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Host resolution result.",
                content = [Content(schema = Schema(implementation = TenantResolutionResponse::class))],
            ),
        ],
    )
    fun resolve(request: HttpServletRequest): TenantResolutionResponse {
        val resolution = tenantDomainResolver.resolve(request.getHeader("Host"), baseDomain)
        return TenantResolutionResponse(
            host = resolution.host,
            kind = resolution.kind.name,
            state = resolution.state.name,
            tenantId = resolution.tenantId,
            tenantSlug = resolution.tenantSlug,
            tenantStatus = resolution.tenantStatus,
            domainStatus = resolution.domainStatus,
        )
    }
}
