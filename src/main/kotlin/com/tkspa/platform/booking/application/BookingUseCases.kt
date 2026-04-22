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

package com.tkspa.platform.booking.application

import com.tkspa.platform.booking.domain.Booking
import java.time.Instant
import java.util.UUID

interface BookingLifecycleUseCase {
    fun createBooking(command: CreateBookingCommand): Booking

    fun checkIn(command: CheckInBookingCommand): Booking

    fun complete(command: CompleteBookingCommand): Booking

    fun cancel(command: CancelBookingCommand): Booking

    fun reschedule(command: RescheduleBookingCommand): Booking
}

interface AvailabilityUseCase {
    fun queryAvailability(query: AvailabilityQuery): AvailabilityResult
}

interface CreateBookingCommand {
    val tenantId: UUID
    val branchId: UUID
    val customerId: UUID
    val serviceIds: List<UUID>
    val preferredStaffId: UUID?
    val startsAt: Instant
    val source: String
    val actorId: UUID?
}

interface CheckInBookingCommand {
    val tenantId: UUID
    val branchId: UUID
    val bookingId: UUID
    val actorId: UUID
}

interface CompleteBookingCommand : CheckInBookingCommand

interface CancelBookingCommand : CheckInBookingCommand {
    val reason: String
}

interface RescheduleBookingCommand : CheckInBookingCommand {
    val newStartsAt: Instant
    val reason: String
}

interface AvailabilityQuery {
    val tenantId: UUID
    val branchId: UUID
    val serviceIds: List<UUID>
    val preferredStaffId: UUID?
    val from: Instant
    val to: Instant
}

interface AvailabilityResult {
    val slots: List<AvailableSlot>
}

interface AvailableSlot {
    val startsAt: Instant
    val endsAt: Instant
    val staffMemberId: UUID?
}
