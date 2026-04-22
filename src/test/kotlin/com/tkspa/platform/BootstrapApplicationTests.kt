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

package com.tkspa.platform

import com.tkspa.platform.platform.PlatformController
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class BootstrapApplicationTests {
    @Test
    fun platformStatusReportsServiceHealth() {
        val response = PlatformController().status()

        assertEquals("tkspa-platform", response.service)
        assertEquals("ok", response.status)
    }
}
