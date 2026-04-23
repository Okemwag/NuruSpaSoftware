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

package com.tkspa.platform.platform.adapter

import com.tkspa.platform.platform.application.TenantProvisioningUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.headers.Header
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/platform/tenants")
@Tag(name = "Tenant Provisioning", description = "Tenant onboarding and domain bootstrap APIs.")
class TenantProvisioningController(
    private val tenantProvisioningUseCase: TenantProvisioningUseCase,
) {
    @PostMapping
    @Operation(
        summary = "Provision a tenant",
        description =
            "Creates the tenant, platform subdomain, default branch, settings, branding defaults, owner account, " +
                "trial subscription, audit entry, and tenant.provisioned outbox event in one transactional flow. " +
                "The Idempotency-Key header is required so client retries after timeouts return the same tenant.",
        responses = [
            ApiResponse(
                responseCode = "201",
                description = "Tenant provisioned. Retrying the same request with the same Idempotency-Key returns this tenant.",
                headers = [
                    Header(
                        name = "Idempotency-Key",
                        description = "Client-supplied key used to make tenant signup retries safe.",
                    ),
                ],
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = TenantProvisioningResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "400",
                description = "Malformed request or missing Idempotency-Key header.",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "409",
                description = "Reserved slug, duplicate slug/domain, idempotency-key mismatch, or in-progress request.",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
            ApiResponse(
                responseCode = "422",
                description = "Requested trial plan does not exist.",
                content = [Content(schema = Schema(implementation = ApiErrorResponse::class))],
            ),
        ],
    )
    fun provisionTenant(
        @Parameter(
            description = "Unique key for this tenant signup attempt. Reuse it for retries of the exact same payload.",
            required = true,
            example = "signup_glowspa_20260423_001",
        )
        @RequestHeader("Idempotency-Key")
        idempotencyKey: String,
        @RequestBody request: TenantProvisioningRequest,
        servletRequest: HttpServletRequest,
    ): ResponseEntity<TenantProvisioningResponse> {
        val provisionedTenant =
            tenantProvisioningUseCase.provisionTenant(
                HttpProvisionTenantCommand(
                    idempotencyKey = idempotencyKey,
                    slug = request.slug,
                    legalName = request.legalName,
                    displayName = request.displayName,
                    ownerEmail = request.ownerEmail,
                    ownerDisplayName = request.ownerDisplayName,
                    defaultBranchName = request.defaultBranchName ?: request.displayName,
                    countryCode = request.countryCode ?: "KE",
                    currencyCode = request.currencyCode ?: "KES",
                    defaultTimezone = request.defaultTimezone ?: "Africa/Nairobi",
                    trialPlanCode = request.trialPlanCode ?: "starter",
                    actorId = null,
                    actorType = "self_signup",
                    sourceIp = servletRequest.remoteAddr,
                    userAgent = servletRequest.getHeader("User-Agent"),
                ),
            )

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(
                TenantProvisioningResponse(
                    tenantId = provisionedTenant.tenant.id,
                    slug = provisionedTenant.tenant.slug,
                    status = provisionedTenant.tenant.status,
                    primaryHost = provisionedTenant.primaryDomain.host,
                    defaultBranchId = provisionedTenant.defaultBranch.id,
                    settingsId = provisionedTenant.settings.id,
                    brandingId = provisionedTenant.branding.id,
                    subscriptionId = provisionedTenant.subscription.id,
                    ownerUserId = provisionedTenant.ownerUserId,
                ),
            )
    }
}
