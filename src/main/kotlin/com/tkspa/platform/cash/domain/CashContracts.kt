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

package com.tkspa.platform.cash.domain

import com.tkspa.platform.common.domain.BranchScoped
import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface CashDrawerSession :
    Identified,
    BranchScoped,
    LifecycleRecord {
    val openedBy: UUID
    val closedBy: UUID?
    val openedAt: Instant
    val closedAt: Instant?
    val openingFloat: BigDecimal
    val expectedCash: BigDecimal?
    val actualCash: BigDecimal?
}

interface CashDrawerEntry :
    Identified,
    BranchScoped {
    val drawerSessionId: UUID
    val entryType: String
    val amount: BigDecimal
    val reason: String?
    val actorId: UUID
}
