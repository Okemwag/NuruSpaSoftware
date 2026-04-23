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

package com.tkspa.platform.common.tenant

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TenantContextHolderTests {
    @Test
    fun storesAndClearsContext() {
        val tenantId = UUID.fromString("9f1f578c-6333-4976-87af-79761d26f3c8")
        val context =
            TenantContext(
                host = "glowspa.tkspa.com",
                tenantId = tenantId,
                tenantSlug = "glowspa",
                domainStatus = "active",
                tenantStatus = "trialing",
                resolutionState = "ACTIVE",
            )

        TenantContextHolder.set(context)

        assertEquals(context, TenantContextHolder.current())

        TenantContextHolder.clear()

        assertNull(TenantContextHolder.current())
    }
}
