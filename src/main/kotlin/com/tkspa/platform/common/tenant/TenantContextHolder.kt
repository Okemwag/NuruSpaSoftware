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

object TenantContextHolder {
    private val context = ThreadLocal<TenantContext>()

    fun set(value: TenantContext) {
        context.set(value)
    }

    fun current(): TenantContext? = context.get()

    fun clear() {
        context.remove()
    }
}
