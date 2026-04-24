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

class TenantDomainResolverTests {
    @Test
    fun normalizesHostBeforeLookup() {
        val tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8")
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findByHost(host: String): TenantDomain? {
                            assertEquals("glowspa.tkspa.com", host)

                            return TenantDomain(
                                tenantId = tenantId,
                                tenantSlug = "glowspa",
                                tenantStatus = "trialing",
                                host = host,
                                domainType = "platform_subdomain",
                                status = "active",
                            )
                        }
                    },
            )

        val resolution = resolver.resolve("GLOWSPA.tkspa.com:8080", "tkspa.com")

        assertEquals(TenantResolutionState.ACTIVE, resolution.state)
        assertEquals(tenantId, resolution.tenantId)
        assertEquals("glowspa", resolution.tenantSlug)
    }

    @Test
    fun resolvesPlatformHostWithoutRepositoryLookup() {
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findByHost(host: String): TenantDomain? = error("Repository should not be called")
                    },
            )

        val resolution = resolver.resolve("app.tkspa.com", "tkspa.com")

        assertEquals(TenantHostKind.PLATFORM, resolution.kind)
        assertEquals(TenantResolutionState.PLATFORM_HOST, resolution.state)
    }

    @Test
    fun resolvesUnknownTenantSubdomain() {
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findByHost(host: String): TenantDomain? = null
                    },
            )

        val resolution = resolver.resolve("missing.tkspa.com", "tkspa.com")

        assertEquals(TenantHostKind.TENANT, resolution.kind)
        assertEquals(TenantResolutionState.UNKNOWN_HOST, resolution.state)
    }

    @Test
    fun exposesSuspendedTenantState() {
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findByHost(host: String): TenantDomain? =
                            TenantDomain(
                                tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8"),
                                tenantSlug = "glowspa",
                                tenantStatus = "suspended",
                                host = host,
                                domainType = "platform_subdomain",
                                status = "active",
                            )
                    },
            )

        val resolution = resolver.resolve("glowspa.tkspa.com", "tkspa.com")

        assertEquals(TenantResolutionState.TENANT_SUSPENDED, resolution.state)
    }

    @Test
    fun exposesPendingCustomDomainState() {
        val resolver =
            TenantDomainResolver(
                tenantDomainRepository =
                    object : TenantDomainRepository {
                        override fun findByHost(host: String): TenantDomain? =
                            TenantDomain(
                                tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8"),
                                tenantSlug = "glowspa",
                                tenantStatus = "trialing",
                                host = host,
                                domainType = "custom_domain",
                                status = "pending_verification",
                            )
                    },
            )

        val resolution = resolver.resolve("app.glowspa.co.ke", "tkspa.com")

        assertEquals(TenantHostKind.CUSTOM_DOMAIN, resolution.kind)
        assertEquals(TenantResolutionState.DOMAIN_PENDING_VERIFICATION, resolution.state)
    }

    @Test
    fun exposesSuspendedDomainState() {
        val resolution = resolverForDomain(domainStatus = "suspended").resolve("glowspa.tkspa.com", "tkspa.com")

        assertEquals(TenantResolutionState.DOMAIN_SUSPENDED, resolution.state)
    }

    @Test
    fun exposesArchivedDomainState() {
        val resolution = resolverForDomain(domainStatus = "archived").resolve("glowspa.tkspa.com", "tkspa.com")

        assertEquals(TenantResolutionState.DOMAIN_ARCHIVED, resolution.state)
    }

    @Test
    fun exposesVerifiedButInactiveDomainState() {
        val resolution = resolverForDomain(domainStatus = "verified").resolve("glowspa.tkspa.com", "tkspa.com")

        assertEquals(TenantResolutionState.DOMAIN_VERIFIED_INACTIVE, resolution.state)
    }

    @Test
    fun exposesArchivedTenantState() {
        val resolution = resolverForDomain(tenantStatus = "archived").resolve("glowspa.tkspa.com", "tkspa.com")

        assertEquals(TenantResolutionState.TENANT_ARCHIVED, resolution.state)
    }

    @Test
    fun exposesInactiveTenantState() {
        val resolution = resolverForDomain(tenantStatus = "canceled").resolve("glowspa.tkspa.com", "tkspa.com")

        assertEquals(TenantResolutionState.TENANT_INACTIVE, resolution.state)
    }

    @Test
    fun resolvesActiveCustomDomain() {
        val resolution =
            resolverForDomain(domainType = "custom_domain")
                .resolve("app.glowspa.co.ke", "tkspa.com")

        assertEquals(TenantHostKind.CUSTOM_DOMAIN, resolution.kind)
        assertEquals(TenantResolutionState.ACTIVE, resolution.state)
    }

    private fun resolverForDomain(
        tenantStatus: String = "trialing",
        domainStatus: String = "active",
        domainType: String = "platform_subdomain",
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
                            domainType = domainType,
                            status = domainStatus,
                        )
                },
        )
}
