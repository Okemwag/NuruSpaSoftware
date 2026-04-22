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

package com.tkspa.platform.staff.application

import com.tkspa.platform.staff.domain.Shift
import com.tkspa.platform.staff.domain.StaffMember
import java.time.Instant
import java.util.UUID

interface StaffManagementUseCase {
    fun createStaffMember(command: CreateStaffMemberCommand): StaffMember

    fun assignCompetency(command: AssignCompetencyCommand): StaffMember
}

interface StaffSchedulingUseCase {
    fun scheduleShift(command: ScheduleShiftCommand): Shift
}

interface CreateStaffMemberCommand {
    val tenantId: UUID
    val primaryBranchId: UUID
    val fullName: String
    val email: String?
    val actorId: UUID
}

interface AssignCompetencyCommand {
    val tenantId: UUID
    val staffMemberId: UUID
    val competencyCode: String
    val level: String
    val actorId: UUID
}

interface ScheduleShiftCommand {
    val tenantId: UUID
    val branchId: UUID
    val staffMemberId: UUID
    val startsAt: Instant
    val endsAt: Instant
    val actorId: UUID
}
