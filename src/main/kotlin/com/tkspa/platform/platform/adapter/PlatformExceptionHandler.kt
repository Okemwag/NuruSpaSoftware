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

import com.tkspa.platform.identity.application.IdentityBranchNotFoundException
import com.tkspa.platform.identity.application.IdentityException
import com.tkspa.platform.identity.application.IdentityRoleNotFoundException
import com.tkspa.platform.identity.application.IdentityTenantNotFoundException
import com.tkspa.platform.identity.application.IdentityUserNotFoundException
import com.tkspa.platform.platform.application.IdempotencyKeyConflictException
import com.tkspa.platform.platform.application.ReservedTenantSlugException
import com.tkspa.platform.platform.application.TenantHostAlreadyExistsException
import com.tkspa.platform.platform.application.TenantProvisioningException
import com.tkspa.platform.platform.application.TenantProvisioningInProgressException
import com.tkspa.platform.platform.application.TenantSlugAlreadyExistsException
import com.tkspa.platform.platform.application.TrialPlanNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MissingRequestHeaderException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class PlatformExceptionHandler {
    @ExceptionHandler(TenantProvisioningException::class)
    fun handleTenantProvisioningException(exception: TenantProvisioningException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity
            .status(exception.status())
            .body(ApiErrorResponse(code = exception.code, message = exception.message ?: exception.code))

    @ExceptionHandler(IdentityException::class)
    fun handleIdentityException(exception: IdentityException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity
            .status(exception.status())
            .body(ApiErrorResponse(code = exception.code, message = exception.message))

    @ExceptionHandler(MissingRequestHeaderException::class)
    fun handleMissingHeader(exception: MissingRequestHeaderException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiErrorResponse(code = "missing_header", message = "Missing required header '${exception.headerName}'."))

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(exception: IllegalArgumentException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ApiErrorResponse(code = "invalid_request", message = exception.message ?: "Invalid request."))

    private fun TenantProvisioningException.status(): HttpStatus =
        when (this) {
            is ReservedTenantSlugException -> HttpStatus.CONFLICT
            is TenantSlugAlreadyExistsException -> HttpStatus.CONFLICT
            is TenantHostAlreadyExistsException -> HttpStatus.CONFLICT
            is TrialPlanNotFoundException -> HttpStatus.UNPROCESSABLE_ENTITY
            is IdempotencyKeyConflictException -> HttpStatus.CONFLICT
            is TenantProvisioningInProgressException -> HttpStatus.CONFLICT
            else -> HttpStatus.CONFLICT
        }

    private fun IdentityException.status(): HttpStatus =
        when (this) {
            is IdentityTenantNotFoundException -> HttpStatus.NOT_FOUND
            is IdentityUserNotFoundException -> HttpStatus.NOT_FOUND
            is IdentityRoleNotFoundException -> HttpStatus.UNPROCESSABLE_ENTITY
            is IdentityBranchNotFoundException -> HttpStatus.UNPROCESSABLE_ENTITY
        }
}
