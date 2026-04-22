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

package com.tkspa.platform.crm.domain

import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.TenantScoped
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface Customer :
    Identified,
    TenantScoped,
    LifecycleRecord {
    val fullName: String
    val phoneNumber: String
    val email: String?
    val preferredChannel: String?
}

interface CustomerPreference :
    Identified,
    TenantScoped {
    val customerId: UUID
    val preferenceType: String
    val preferenceValue: String
}

interface VisitHistory :
    Identified,
    TenantScoped {
    val customerId: UUID
    val branchId: UUID
    val bookingId: UUID?
    val saleId: UUID?
    val visitedAt: Instant
}

interface CustomerBalanceEntry :
    Identified,
    TenantScoped {
    val customerId: UUID
    val ledgerType: String
    val amount: BigDecimal
    val currencyCode: String
    val reference: String?
}
