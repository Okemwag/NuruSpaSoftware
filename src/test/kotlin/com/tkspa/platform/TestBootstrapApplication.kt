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

import org.springframework.boot.fromApplication
import org.springframework.boot.with

fun main(args: Array<String>) {
    fromApplication<BootstrapApplication>().with(TestcontainersConfiguration::class).run(*args)
}
