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

package com.tkspa.platform.crm.application

import com.tkspa.platform.crm.domain.Customer
import java.util.UUID

interface CustomerManagementUseCase {
    fun createOrFindCustomer(command: CreateOrFindCustomerCommand): Customer

    fun updateConsent(command: UpdateCustomerConsentCommand): Customer
}

interface CustomerSegmentationUseCase {
    fun assignSegment(command: AssignCustomerSegmentCommand)
}

interface CreateOrFindCustomerCommand {
    val tenantId: UUID
    val fullName: String
    val phoneNumber: String
    val email: String?
    val actorId: UUID?
}

interface UpdateCustomerConsentCommand {
    val tenantId: UUID
    val customerId: UUID
    val channel: String
    val marketingOptIn: Boolean
    val actorId: UUID
}

interface AssignCustomerSegmentCommand {
    val tenantId: UUID
    val customerId: UUID
    val segmentCode: String
    val reason: String
}
