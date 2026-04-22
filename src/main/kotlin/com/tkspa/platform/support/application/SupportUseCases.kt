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

package com.tkspa.platform.support.application

import com.tkspa.platform.support.domain.SupportSession
import java.util.UUID

interface SupportSessionUseCase {
    fun startSupportSession(command: StartSupportSessionCommand): SupportSession

    fun endSupportSession(command: EndSupportSessionCommand)
}

interface TenantDiagnosticsUseCase {
    fun runDiagnostic(command: RunTenantDiagnosticCommand)
}

interface StartSupportSessionCommand {
    val tenantId: UUID
    val supportUserId: UUID
    val reason: String
}

interface EndSupportSessionCommand {
    val supportSessionId: UUID
    val actorId: UUID
}

interface RunTenantDiagnosticCommand {
    val tenantId: UUID
    val diagnosticType: String
    val actorId: UUID
}
