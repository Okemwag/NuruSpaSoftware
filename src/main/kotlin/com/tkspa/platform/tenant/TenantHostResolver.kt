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

object TenantHostResolver {
    private val reservedSubdomains =
        setOf(
            "www",
            "api",
            "app",
            "admin",
            "mail",
            "support",
            "docs",
            "status",
            "help",
        )

    fun resolveTenantSlug(
        hostHeader: String?,
        baseDomain: String,
    ): String? {
        val host = normalizedHost(hostHeader)
        val normalizedBaseDomain = baseDomain.lowercase().trim().removePrefix(".")
        val suffix = ".$normalizedBaseDomain"

        if (!host.endsWith(suffix)) {
            return null
        }

        val subdomain = host.removeSuffix(suffix)
        if (subdomain.isBlank() || "." in subdomain || subdomain in reservedSubdomains) {
            return null
        }

        return subdomain
    }

    fun isPlatformHost(
        hostHeader: String?,
        baseDomain: String,
    ): Boolean {
        val host = normalizedHost(hostHeader)
        val normalizedBaseDomain = baseDomain.lowercase().trim().removePrefix(".")
        if (host == normalizedBaseDomain) {
            return true
        }
        val suffix = ".$normalizedBaseDomain"
        if (!host.endsWith(suffix)) {
            return false
        }
        return host.removeSuffix(suffix) in reservedSubdomains
    }

    fun normalizedHost(hostHeader: String?): String =
        hostHeader
            ?.substringBefore(':')
            ?.lowercase()
            ?.trim()
            .orEmpty()
}
