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

import com.tkspa.platform.common.tenant.TenantContextHolder
import jakarta.servlet.FilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TenantContextFilterTests {
    @Test
    fun setsAndClearsTenantContextForRequest() {
        val tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8")
        val filter =
            TenantContextFilter(
                baseDomain = "tkspa.com",
                tenantDomainResolver =
                    TenantDomainResolver(
                        tenantDomainRepository =
                            object : TenantDomainRepository {
                                override fun findByHost(host: String): TenantDomain? =
                                    TenantDomain(
                                        tenantId = tenantId,
                                        tenantSlug = "glowspa",
                                        tenantStatus = "trialing",
                                        host = host,
                                        domainType = "platform_subdomain",
                                        status = "active",
                                    )
                            },
                    ),
            )
        val request = MockHttpServletRequest()
        val response = MockHttpServletResponse()

        request.addHeader("Host", "glowspa.tkspa.com")

        filter.doFilter(
            request,
            response,
            FilterChain { _, _ ->
                val context = TenantContextHolder.current()

                assertEquals("glowspa.tkspa.com", context?.host)
                assertEquals(tenantId, context?.tenantId)
                assertEquals("glowspa", context?.tenantSlug)
                assertEquals("active", context?.domainStatus)
                assertEquals("trialing", context?.tenantStatus)
                assertEquals("ACTIVE", context?.resolutionState)
            },
        )

        assertNull(TenantContextHolder.current())
    }
}
