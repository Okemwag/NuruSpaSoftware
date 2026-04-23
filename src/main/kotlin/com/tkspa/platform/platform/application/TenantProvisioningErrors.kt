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

package com.tkspa.platform.platform.application

sealed class TenantProvisioningException(
    val code: String,
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

class ReservedTenantSlugException(
    slug: String,
) : TenantProvisioningException("tenant_slug_reserved", "Tenant slug '$slug' is reserved.")

class TenantSlugAlreadyExistsException(
    slug: String,
) : TenantProvisioningException("tenant_slug_exists", "Tenant slug '$slug' already exists.")

class TenantHostAlreadyExistsException(
    host: String,
) : TenantProvisioningException("tenant_host_exists", "Tenant host '$host' already exists.")

class TrialPlanNotFoundException(
    planCode: String,
) : TenantProvisioningException("trial_plan_not_found", "Trial plan '$planCode' does not exist.")

class IdempotencyKeyConflictException :
    TenantProvisioningException(
        "idempotency_key_conflict",
        "Idempotency key was already used with a different request.",
    )

class TenantProvisioningInProgressException :
    TenantProvisioningException(
        "tenant_provisioning_in_progress",
        "Tenant provisioning request is already being processed.",
    )

class TenantProvisioningStorageConflictException(
    cause: Throwable,
) : TenantProvisioningException(
        "tenant_provisioning_storage_conflict",
        "Tenant provisioning conflicted with an existing record.",
        cause,
    )
