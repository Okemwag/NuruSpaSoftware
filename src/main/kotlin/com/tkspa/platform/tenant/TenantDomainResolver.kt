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

import org.springframework.stereotype.Service

@Service
class TenantDomainResolver(
    private val tenantDomainRepository: TenantDomainRepository,
) {
    fun resolve(hostHeader: String?): TenantDomain? {
        val host = TenantHostResolver.normalizedHost(hostHeader)
        if (host.isBlank()) {
            return null
        }

        return tenantDomainRepository.findActiveByHost(host)
    }
}
