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

package com.tkspa.platform.booking.domain

import com.tkspa.platform.common.domain.BranchScoped
import com.tkspa.platform.common.domain.Identified
import com.tkspa.platform.common.domain.LifecycleRecord
import com.tkspa.platform.common.domain.VersionedRecord
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

interface Booking :
    Identified,
    BranchScoped,
    LifecycleRecord,
    VersionedRecord {
    val customerId: UUID
    val source: String
    val startsAt: Instant
    val endsAt: Instant
    val pricingSnapshotAmount: BigDecimal
    val currencyCode: String
}

interface BookingItem :
    Identified,
    BranchScoped {
    val bookingId: UUID
    val serviceId: UUID
    val staffMemberId: UUID?
    val resourceId: UUID?
    val startsAt: Instant
    val endsAt: Instant
}

interface ResourceReservation :
    Identified,
    BranchScoped {
    val bookingId: UUID
    val resourceId: UUID
    val startsAt: Instant
    val endsAt: Instant
}

interface BookingStateTransition :
    Identified,
    BranchScoped {
    val bookingId: UUID
    val fromState: String?
    val toState: String
    val reason: String?
    val actorId: UUID
}
