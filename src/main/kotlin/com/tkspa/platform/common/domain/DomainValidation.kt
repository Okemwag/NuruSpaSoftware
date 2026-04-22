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

package com.tkspa.platform.common.domain

object DomainValidation {
    private val slugPattern = Regex("^[a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?$")

    fun requireSlug(
        value: String,
        fieldName: String = "slug",
    ) {
        require(slugPattern.matches(value)) {
            "$fieldName must be 1-63 lowercase letters, digits, or hyphens, and cannot start or end with a hyphen."
        }
    }

    fun requireNotBlank(
        value: String,
        fieldName: String,
    ) {
        require(value.isNotBlank()) { "$fieldName must not be blank." }
    }

    fun requireOneOf(
        value: String,
        allowed: Set<String>,
        fieldName: String,
    ) {
        require(value in allowed) { "$fieldName must be one of ${allowed.sorted()}." }
    }
}
