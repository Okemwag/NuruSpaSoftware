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

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TenantDomainResolverTests {
    @Test
    fun normalizesHostBeforeLookup() {
        val tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8")
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findActiveByHost(host: String): TenantDomain? {
                            assertEquals("glowspa.tkspa.com", host)

                            return TenantDomain(
                                tenantId = tenantId,
                                tenantSlug = "glowspa",
                                host = host,
                                domainType = "platform_subdomain",
                                status = "active",
                            )
                        }
                    },
            )

        val domain = resolver.resolve("GLOWSPA.tkspa.com:8080")

        assertEquals(tenantId, domain?.tenantId)
        assertEquals("glowspa", domain?.tenantSlug)
    }

    @Test
    fun ignoresBlankHosts() {
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findActiveByHost(host: String): TenantDomain? = error("Repository should not be called")
                    },
            )

        assertNull(resolver.resolve(null))
        assertNull(resolver.resolve(""))
    }
}
