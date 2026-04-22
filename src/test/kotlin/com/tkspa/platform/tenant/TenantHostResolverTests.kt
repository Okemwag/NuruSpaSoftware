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

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TenantHostResolverTests {
    @Test
    fun resolvesTenantSubdomain() {
        assertEquals("glowspa", TenantHostResolver.resolveTenantSlug("glowspa.tkspa.com", "tkspa.com"))
    }

    @Test
    fun resolvesTenantSubdomainWithPort() {
        assertEquals("glowspa", TenantHostResolver.resolveTenantSlug("glowspa.tkspa.com:8080", "tkspa.com"))
    }

    @Test
    fun ignoresReservedSubdomains() {
        assertNull(TenantHostResolver.resolveTenantSlug("api.tkspa.com", "tkspa.com"))
        assertNull(TenantHostResolver.resolveTenantSlug("app.tkspa.com", "tkspa.com"))
    }

    @Test
    fun ignoresNonPlatformDomains() {
        assertNull(TenantHostResolver.resolveTenantSlug("example.com", "tkspa.com"))
    }
}
