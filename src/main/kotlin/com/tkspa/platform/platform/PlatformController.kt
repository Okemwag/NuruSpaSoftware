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

package com.tkspa.platform.platform

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/platform")
class PlatformController {
    @GetMapping("/status")
    fun status(): PlatformStatusResponse =
        PlatformStatusResponse(
            service = "tkspa-platform",
            status = "ok",
        )
}

data class PlatformStatusResponse(
    val service: String,
    val status: String,
)
