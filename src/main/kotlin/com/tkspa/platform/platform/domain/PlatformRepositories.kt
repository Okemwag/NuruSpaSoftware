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

package com.tkspa.platform.platform.domain

import java.util.UUID

interface TenantDomainMappingRepository {
    fun save(domain: TenantDomainMappingRecord): TenantDomainMappingRecord

    fun findByHost(host: String): TenantDomainMappingRecord?

    fun findByTenantId(tenantId: UUID): List<TenantDomainMappingRecord>
}

interface TenantBrandingRepository {
    fun save(branding: TenantBrandingRecord): TenantBrandingRecord

    fun findByTenantId(tenantId: UUID): TenantBrandingRecord?
}

