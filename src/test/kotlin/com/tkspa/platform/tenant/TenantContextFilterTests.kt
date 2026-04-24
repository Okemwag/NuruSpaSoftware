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
import kotlin.test.assertFalse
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

    @Test
    fun blocksTenantScopedRequestForSuspendedTenant() {
        val filter =
            TenantContextFilter(
                baseDomain = "tkspa.com",
                tenantDomainResolver = resolverFor(tenantStatus = "suspended"),
            )
        val request = MockHttpServletRequest("GET", "/api/v1/bookings")
        val response = MockHttpServletResponse()
        var continued = false

        request.addHeader("Host", "glowspa.tkspa.com")

        filter.doFilter(
            request,
            response,
            FilterChain { _, _ -> continued = true },
        )

        assertFalse(continued)
        assertEquals(423, response.status)
        assertEquals("""{"code":"tenant_suspended","message":"Tenant is suspended.","host":"glowspa.tkspa.com","state":"TENANT_SUSPENDED"}""", response.contentAsString)
        assertNull(TenantContextHolder.current())
    }

    @Test
    fun allowsTenantResolutionEndpointForPendingDomain() {
        val filter =
            TenantContextFilter(
                baseDomain = "tkspa.com",
                tenantDomainResolver = resolverFor(domainStatus = "pending_verification"),
            )
        val request = MockHttpServletRequest("GET", "/api/v1/tenant-resolution")
        val response = MockHttpServletResponse()
        var continued = false

        request.addHeader("Host", "glowspa.tkspa.com")

        filter.doFilter(
            request,
            response,
            FilterChain { _, _ -> continued = true },
        )

        assertEquals(true, continued)
        assertNull(TenantContextHolder.current())
    }

    @Test
    fun allowsPlatformHostRequests() {
        val filter =
            TenantContextFilter(
                baseDomain = "tkspa.com",
                tenantDomainResolver =
                    TenantDomainResolver(
                        tenantDomainRepository =
                            object : TenantDomainRepository {
                                override fun findByHost(host: String): TenantDomain? = error("Repository should not be called")
                            },
                    ),
            )
        val request = MockHttpServletRequest("GET", "/api/v1/platform/status")
        val response = MockHttpServletResponse()
        var continued = false

        request.addHeader("Host", "app.tkspa.com")

        filter.doFilter(
            request,
            response,
            FilterChain { _, _ -> continued = true },
        )

        assertEquals(true, continued)
        assertNull(TenantContextHolder.current())
    }

    private fun resolverFor(
        tenantStatus: String = "trialing",
        domainStatus: String = "active",
    ): TenantDomainResolver =
        TenantDomainResolver(
            tenantDomainRepository =
                object : TenantDomainRepository {
                    override fun findByHost(host: String): TenantDomain? =
                        TenantDomain(
                            tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8"),
                            tenantSlug = "glowspa",
                            tenantStatus = tenantStatus,
                            host = host,
                            domainType = "platform_subdomain",
                            status = domainStatus,
                        )
                },
        )
}
