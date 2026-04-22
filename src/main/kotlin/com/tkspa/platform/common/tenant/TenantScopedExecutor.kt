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

import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate

@Component
class TenantScopedExecutor(
    private val jdbcTemplate: JdbcTemplate,
    private val transactionTemplate: TransactionTemplate,
) {
    fun <T> execute(block: () -> T): T =
        transactionTemplate.execute {
            val tenantId = TenantContextHolder.current()?.tenantId
            if (tenantId != null) {
                jdbcTemplate.update("SELECT set_config('app.tenant_id', ?, true)", tenantId.toString())
            }

            block()
        } ?: error("Tenant-scoped transaction completed without a result")
}
