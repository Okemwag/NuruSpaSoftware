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

package com.tkspa.platform.platform.application

import com.tkspa.platform.audit.domain.AuditEntryRecord
import com.tkspa.platform.audit.domain.AuditEntryRepository
import com.tkspa.platform.common.domain.OutboxMessageRecord
import com.tkspa.platform.common.domain.OutboxRepository
import com.tkspa.platform.identity.domain.RoleRecord
import com.tkspa.platform.identity.domain.RoleRepository
import com.tkspa.platform.identity.domain.UserAccountRecord
import com.tkspa.platform.identity.domain.UserAccountRepository
import com.tkspa.platform.identity.domain.UserAccountStatus
import com.tkspa.platform.identity.domain.UserRoleAssignmentRecord
import com.tkspa.platform.identity.domain.UserRoleAssignmentRepository
import com.tkspa.platform.platform.domain.TenantBrandingRecord
import com.tkspa.platform.platform.domain.TenantBrandingRepository
import com.tkspa.platform.platform.domain.TenantDomainMappingRecord
import com.tkspa.platform.platform.domain.TenantDomainMappingRepository
import com.tkspa.platform.platform.domain.TenantDomainStatus
import com.tkspa.platform.platform.domain.TenantDomainType
import com.tkspa.platform.platform.domain.TenantProvisioningRequestRepository
import com.tkspa.platform.platform.domain.TenantProvisioningRequestStatus
import com.tkspa.platform.subscription.domain.SubscriptionPlanRepository
import com.tkspa.platform.subscription.domain.SubscriptionStatus
import com.tkspa.platform.subscription.domain.TenantSubscriptionRecord
import com.tkspa.platform.subscription.domain.TenantSubscriptionRepository
import com.tkspa.platform.tenant.domain.BranchRecord
import com.tkspa.platform.tenant.domain.BranchRepository
import com.tkspa.platform.tenant.domain.BranchStatus
import com.tkspa.platform.tenant.domain.TenantRecord
import com.tkspa.platform.tenant.domain.TenantRepository
import com.tkspa.platform.tenant.domain.TenantSettingsRecord
import com.tkspa.platform.tenant.domain.TenantSettingsRepository
import com.tkspa.platform.tenant.domain.TenantStatus
import org.springframework.dao.DuplicateKeyException
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import java.security.MessageDigest
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@Service
class TenantProvisioningService(
    private val tenantProvisioningRequestRepository: TenantProvisioningRequestRepository,
    private val tenantRepository: TenantRepository,
    private val tenantDomainMappingRepository: TenantDomainMappingRepository,
    private val branchRepository: BranchRepository,
    private val tenantSettingsRepository: TenantSettingsRepository,
    private val tenantBrandingRepository: TenantBrandingRepository,
    private val subscriptionPlanRepository: SubscriptionPlanRepository,
    private val tenantSubscriptionRepository: TenantSubscriptionRepository,
    private val userAccountRepository: UserAccountRepository,
    private val roleRepository: RoleRepository,
    private val userRoleAssignmentRepository: UserRoleAssignmentRepository,
    private val auditEntryRepository: AuditEntryRepository,
    private val outboxRepository: OutboxRepository,
    private val objectMapper: ObjectMapper,
    @Value("\${tkspa.platform.base-domain:tkspa.com}")
    private val baseDomain: String,
) : TenantProvisioningUseCase {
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
    private val defaultTenantRoles =
        listOf(
            "owner" to "Owner",
            "branch-manager" to "Branch Manager",
            "receptionist" to "Receptionist",
            "stylist" to "Stylist",
            "inventory-manager" to "Inventory Manager",
            "finance-manager" to "Finance/Payroll Manager",
        )

    @Transactional
    override fun provisionTenant(command: ProvisionTenantCommand): ProvisionedTenant {
        val normalizedSlug = command.slug.trim().lowercase()
        val normalizedHost = "$normalizedSlug.${baseDomain.lowercase()}"
        val normalizedOwnerEmail = command.ownerEmail.trim().lowercase()
        val normalizedPlanCode = command.trialPlanCode.trim().lowercase()
        val fingerprint = command.fingerprint(normalizedSlug, normalizedOwnerEmail, normalizedPlanCode)
        val provisioningRequest =
            tenantProvisioningRequestRepository.createProcessing(
                idempotencyKey = command.idempotencyKey.trim(),
                requestFingerprint = fingerprint,
            )

        if (provisioningRequest.requestFingerprint != fingerprint) {
            throw IdempotencyKeyConflictException()
        }
        if (provisioningRequest.status == TenantProvisioningRequestStatus.COMPLETED) {
            return loadProvisionedTenant(provisioningRequest.tenantId!!, normalizedOwnerEmail)
        }
        if (provisioningRequest.status != TenantProvisioningRequestStatus.PROCESSING) {
            throw TenantProvisioningInProgressException()
        }

        if (normalizedSlug in reservedSubdomains) {
            throw ReservedTenantSlugException(normalizedSlug)
        }
        if (tenantRepository.findBySlug(normalizedSlug) != null) {
            throw TenantSlugAlreadyExistsException(normalizedSlug)
        }
        if (tenantDomainMappingRepository.findByHost(normalizedHost) != null) {
            throw TenantHostAlreadyExistsException(normalizedHost)
        }

        val plan = subscriptionPlanRepository.findByCode(normalizedPlanCode) ?: throw TrialPlanNotFoundException(normalizedPlanCode)

        val now = Instant.now()
        val tenantId = UUID.randomUUID()
        val branchId = UUID.randomUUID()
        try {
            val tenant =
                tenantRepository.save(
                    TenantRecord(
                        id = tenantId,
                        slug = normalizedSlug,
                        legalName = command.legalName.trim(),
                        displayName = command.displayName.trim(),
                        status = TenantStatus.TRIALING,
                    ),
                )
            val domain =
                tenantDomainMappingRepository.save(
                    TenantDomainMappingRecord(
                        id = UUID.randomUUID(),
                        tenantId = tenant.id,
                        host = normalizedHost,
                        domainType = TenantDomainType.PLATFORM_SUBDOMAIN,
                        status = TenantDomainStatus.ACTIVE,
                        verificationToken = null,
                    ),
                )
            val branch =
                branchRepository.save(
                    BranchRecord(
                        id = branchId,
                        tenantId = tenant.id,
                        name = command.defaultBranchName.trim(),
                        timezone = command.defaultTimezone.trim(),
                        status = BranchStatus.ACTIVE,
                        createdAt = now,
                        updatedAt = now,
                        createdBy = command.actorId,
                    ),
                )
            val settings =
                tenantSettingsRepository.save(
                    TenantSettingsRecord(
                        id = UUID.randomUUID(),
                        tenantId = tenant.id,
                        countryCode = command.countryCode.trim().uppercase(),
                        currencyCode = command.currencyCode.trim().uppercase(),
                        defaultTimezone = command.defaultTimezone.trim(),
                    ),
                )
            val branding =
                tenantBrandingRepository.save(
                    TenantBrandingRecord(
                        id = UUID.randomUUID(),
                        tenantId = tenant.id,
                        logoUrl = null,
                        primaryColor = "#1F7A8C",
                        receiptFooter = "Thank you for choosing ${tenant.displayName}.",
                    ),
                )
            val subscription =
                tenantSubscriptionRepository.save(
                    TenantSubscriptionRecord(
                        id = UUID.randomUUID(),
                        tenantId = tenant.id,
                        planId = plan.id,
                        trialEndsAt = now.plus(14, ChronoUnit.DAYS),
                        currentPeriodEndsAt = now.plus(14, ChronoUnit.DAYS),
                        status = SubscriptionStatus.TRIALING,
                    ),
                )
            val owner =
                userAccountRepository.save(
                    UserAccountRecord(
                        id = UUID.randomUUID(),
                        email = normalizedOwnerEmail,
                        phoneNumber = null,
                        displayName = command.ownerDisplayName.trim(),
                        identityProviderSubject = null,
                        status = UserAccountStatus.INVITED,
                    ),
                )
            val roles =
                defaultTenantRoles.associate { (code, name) ->
                    code to
                        roleRepository.save(
                            RoleRecord(
                                id = UUID.randomUUID(),
                                tenantId = tenant.id,
                                code = code,
                                name = name,
                            ),
                        )
                }
            val ownerRole = roles.getValue("owner")
            userRoleAssignmentRepository.save(
                UserRoleAssignmentRecord(
                    id = UUID.randomUUID(),
                    tenantId = tenant.id,
                    userId = owner.id,
                    roleId = ownerRole.id,
                    branchId = null,
                    effectiveFrom = now,
                    effectiveTo = null,
                ),
            )

            val auditState =
                mapOf(
                    "schemaVersion" to 1,
                    "tenantId" to tenant.id,
                    "slug" to tenant.slug,
                    "displayName" to tenant.displayName,
                    "ownerUserId" to owner.id,
                    "ownerEmail" to normalizedOwnerEmail,
                    "primaryHost" to domain.host,
                    "defaultBranchId" to branch.id,
                    "trialPlanCode" to normalizedPlanCode,
                    "subscriptionId" to subscription.id,
                )
            auditEntryRepository.append(
                AuditEntryRecord(
                    id = UUID.randomUUID(),
                    tenantId = tenant.id,
                    branchId = branch.id,
                    actorId = command.actorId,
                    actorType = command.actorType.trim(),
                    action = "tenant.provisioned",
                    entityType = "platform_tenant",
                    entityId = tenant.id,
                    reason = "Initial tenant provisioning",
                    beforeState = null,
                    afterState = objectMapper.writeValueAsString(auditState),
                    sourceIp = command.sourceIp,
                    userAgent = command.userAgent,
                    supportSessionId = null,
                    createdAt = now,
                ),
            )

            outboxRepository.append(
                OutboxMessageRecord(
                    id = UUID.randomUUID(),
                    aggregateType = "platform_tenant",
                    aggregateId = tenant.id,
                    eventType = "tenant.provisioned",
                    eventVersion = 1,
                    payload =
                        objectMapper.writeValueAsString(
                            mapOf(
                                "schemaVersion" to 1,
                                "tenantId" to tenant.id,
                                "slug" to tenant.slug,
                                "legalName" to tenant.legalName,
                                "displayName" to tenant.displayName,
                                "ownerUserId" to owner.id,
                                "ownerEmail" to normalizedOwnerEmail,
                                "domainHost" to domain.host,
                                "branchId" to branch.id,
                                "settingsId" to settings.id,
                                "brandingId" to branding.id,
                                "subscriptionId" to subscription.id,
                                "planCode" to plan.code,
                                "occurredAt" to now.toString(),
                            ),
                        ),
                    headers =
                        objectMapper.writeValueAsString(
                            mapOf(
                                "tenant_id" to tenant.id.toString(),
                                "event_schema_version" to "1",
                            ),
                        ),
                    nextAttemptAt = now,
                    publishedAt = null,
                    createdAt = now,
                ),
            )
            tenantProvisioningRequestRepository.markCompleted(command.idempotencyKey.trim(), tenant.id)

            return ProvisionedTenant(
                tenant = tenant,
                primaryDomain = domain,
                defaultBranch = branch,
                settings = settings,
                branding = branding,
                subscription = subscription,
                ownerUserId = owner.id,
            )
        } catch (ex: DuplicateKeyException) {
            throw TenantProvisioningStorageConflictException(ex)
        }
    }

    private fun loadProvisionedTenant(
        tenantId: UUID,
        ownerEmail: String,
    ): ProvisionedTenant {
        val tenant = tenantRepository.findById(tenantId) ?: error("Provisioned tenant '$tenantId' was not found.")
        val primaryDomain =
            tenantDomainMappingRepository.findByTenantId(tenantId).firstOrNull {
                it.domainType == TenantDomainType.PLATFORM_SUBDOMAIN
            } ?: error("Provisioned tenant '$tenantId' has no platform subdomain.")
        val defaultBranch =
            branchRepository.findByTenantId(tenantId).firstOrNull()
                ?: error("Provisioned tenant '$tenantId' has no default branch.")
        val settings =
            tenantSettingsRepository.findByTenantId(tenantId)
                ?: error("Provisioned tenant '$tenantId' has no settings.")
        val branding =
            tenantBrandingRepository.findByTenantId(tenantId)
                ?: error("Provisioned tenant '$tenantId' has no branding.")
        val subscription =
            tenantSubscriptionRepository.findCurrentByTenantId(tenantId)
                ?: error("Provisioned tenant '$tenantId' has no current subscription.")
        val owner =
            userAccountRepository.findByEmail(ownerEmail)
                ?: error("Provisioned tenant '$tenantId' has no owner account.")

        return ProvisionedTenant(
            tenant = tenant,
            primaryDomain = primaryDomain,
            defaultBranch = defaultBranch,
            settings = settings,
            branding = branding,
            subscription = subscription,
            ownerUserId = owner.id,
        )
    }

    private fun ProvisionTenantCommand.fingerprint(
        normalizedSlug: String,
        normalizedOwnerEmail: String,
        normalizedPlanCode: String,
    ): String {
        val material =
            listOf(
                normalizedSlug,
                legalName.trim(),
                displayName.trim(),
                normalizedOwnerEmail,
                ownerDisplayName.trim(),
                defaultBranchName.trim(),
                countryCode.trim().uppercase(),
                currencyCode.trim().uppercase(),
                defaultTimezone.trim(),
                normalizedPlanCode,
            ).joinToString("|")
        val digest = MessageDigest.getInstance("SHA-256").digest(material.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
