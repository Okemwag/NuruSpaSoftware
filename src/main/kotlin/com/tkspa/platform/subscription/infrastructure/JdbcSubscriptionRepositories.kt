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

package com.tkspa.platform.subscription.infrastructure

import com.tkspa.platform.subscription.domain.FeatureEntitlementRecord
import com.tkspa.platform.subscription.domain.FeatureEntitlementRepository
import com.tkspa.platform.subscription.domain.SubscriptionInvoiceRecord
import com.tkspa.platform.subscription.domain.SubscriptionInvoiceRepository
import com.tkspa.platform.subscription.domain.SubscriptionPlanRecord
import com.tkspa.platform.subscription.domain.SubscriptionPlanRepository
import com.tkspa.platform.subscription.domain.TenantSubscriptionRecord
import com.tkspa.platform.subscription.domain.TenantSubscriptionRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.util.UUID

@Repository
class JdbcSubscriptionPlanRepository(
    private val jdbcTemplate: JdbcTemplate,
) : SubscriptionPlanRepository {
    override fun save(plan: SubscriptionPlanRecord): SubscriptionPlanRecord {
        jdbcTemplate.update(
            """
            INSERT INTO subscription_plans (
                id, code, name, monthly_price, included_branches, included_staff_seats, status
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (code) DO UPDATE SET
                name = EXCLUDED.name,
                monthly_price = EXCLUDED.monthly_price,
                included_branches = EXCLUDED.included_branches,
                included_staff_seats = EXCLUDED.included_staff_seats,
                status = EXCLUDED.status,
                updated_at = now(),
                version = subscription_plans.version + 1
            """.trimIndent(),
            plan.id,
            plan.code,
            plan.name,
            plan.monthlyPrice,
            plan.includedBranches,
            plan.includedStaffSeats,
            plan.status,
        )
        return findByCode(plan.code) ?: plan
    }

    override fun findByCode(code: String): SubscriptionPlanRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM subscription_plans WHERE code = ?",
                { rs, _ -> rs.toSubscriptionPlanRecord() },
                code,
            ).firstOrNull()

    override fun findById(id: UUID): SubscriptionPlanRecord? =
        jdbcTemplate
            .query(
                "SELECT * FROM subscription_plans WHERE id = ?",
                { rs, _ -> rs.toSubscriptionPlanRecord() },
                id,
            ).firstOrNull()

    private fun ResultSet.toSubscriptionPlanRecord(): SubscriptionPlanRecord =
        SubscriptionPlanRecord(
            id = getObject("id", UUID::class.java),
            code = getString("code"),
            name = getString("name"),
            monthlyPrice = getBigDecimal("monthly_price"),
            includedBranches = getInt("included_branches"),
            includedStaffSeats = getInt("included_staff_seats"),
            status = getString("status"),
        )
}

@Repository
class JdbcFeatureEntitlementRepository(
    private val jdbcTemplate: JdbcTemplate,
) : FeatureEntitlementRepository {
    override fun save(entitlement: FeatureEntitlementRecord): FeatureEntitlementRecord {
        jdbcTemplate.update(
            """
            INSERT INTO feature_entitlements (id, plan_id, feature_code, limit_value)
            VALUES (?, ?, ?, ?)
            ON CONFLICT (plan_id, feature_code) DO UPDATE SET
                limit_value = EXCLUDED.limit_value,
                updated_at = now(),
                version = feature_entitlements.version + 1
            """.trimIndent(),
            entitlement.id,
            entitlement.planId,
            entitlement.featureCode,
            entitlement.limitValue,
        )
        return entitlement
    }

    override fun findByPlanId(planId: UUID): List<FeatureEntitlementRecord> =
        jdbcTemplate.query(
            "SELECT * FROM feature_entitlements WHERE plan_id = ? ORDER BY feature_code",
            { rs, _ -> rs.toFeatureEntitlementRecord() },
            planId,
        )

    private fun ResultSet.toFeatureEntitlementRecord(): FeatureEntitlementRecord =
        FeatureEntitlementRecord(
            id = getObject("id", UUID::class.java),
            planId = getObject("plan_id", UUID::class.java),
            featureCode = getString("feature_code"),
            limitValue = getObject("limit_value") as Long?,
        )
}

@Repository
class JdbcTenantSubscriptionRepository(
    private val jdbcTemplate: JdbcTemplate,
) : TenantSubscriptionRepository {
    override fun save(subscription: TenantSubscriptionRecord): TenantSubscriptionRecord {
        jdbcTemplate.update(
            """
            INSERT INTO tenant_subscriptions (
                id, tenant_id, plan_id, trial_ends_at, current_period_ends_at, status
            )
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                plan_id = EXCLUDED.plan_id,
                trial_ends_at = EXCLUDED.trial_ends_at,
                current_period_ends_at = EXCLUDED.current_period_ends_at,
                status = EXCLUDED.status,
                updated_at = now(),
                version = tenant_subscriptions.version + 1
            """.trimIndent(),
            subscription.id,
            subscription.tenantId,
            subscription.planId,
            subscription.trialEndsAt?.let(Timestamp::from),
            subscription.currentPeriodEndsAt?.let(Timestamp::from),
            subscription.status,
        )
        return findCurrentByTenantId(subscription.tenantId) ?: subscription
    }

    override fun findCurrentByTenantId(tenantId: UUID): TenantSubscriptionRecord? =
        jdbcTemplate
            .query(
                """
                SELECT *
                FROM tenant_subscriptions
                WHERE tenant_id = ?
                  AND status IN ('trialing', 'active', 'grace_period', 'past_due', 'suspended')
                ORDER BY created_at DESC
                LIMIT 1
                """.trimIndent(),
                { rs, _ -> rs.toTenantSubscriptionRecord() },
                tenantId,
            ).firstOrNull()

    private fun ResultSet.toTenantSubscriptionRecord(): TenantSubscriptionRecord =
        TenantSubscriptionRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            planId = getObject("plan_id", UUID::class.java),
            trialEndsAt = getTimestamp("trial_ends_at")?.toInstant(),
            currentPeriodEndsAt = getTimestamp("current_period_ends_at")?.toInstant(),
            status = getString("status"),
        )
}

@Repository
class JdbcSubscriptionInvoiceRepository(
    private val jdbcTemplate: JdbcTemplate,
) : SubscriptionInvoiceRepository {
    override fun save(invoice: SubscriptionInvoiceRecord): SubscriptionInvoiceRecord {
        jdbcTemplate.update(
            """
            INSERT INTO subscription_invoices (
                id, tenant_id, subscription_id, amount_due, currency_code, due_at, status
            )
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (id) DO UPDATE SET
                amount_due = EXCLUDED.amount_due,
                currency_code = EXCLUDED.currency_code,
                due_at = EXCLUDED.due_at,
                status = EXCLUDED.status,
                updated_at = now(),
                version = subscription_invoices.version + 1
            """.trimIndent(),
            invoice.id,
            invoice.tenantId,
            invoice.subscriptionId,
            invoice.amountDue,
            invoice.currencyCode,
            Timestamp.from(invoice.dueAt),
            invoice.status,
        )
        return invoice
    }

    override fun findByTenantId(tenantId: UUID): List<SubscriptionInvoiceRecord> =
        jdbcTemplate.query(
            "SELECT * FROM subscription_invoices WHERE tenant_id = ? ORDER BY due_at DESC",
            { rs, _ -> rs.toSubscriptionInvoiceRecord() },
            tenantId,
        )

    private fun ResultSet.toSubscriptionInvoiceRecord(): SubscriptionInvoiceRecord =
        SubscriptionInvoiceRecord(
            id = getObject("id", UUID::class.java),
            tenantId = getObject("tenant_id", UUID::class.java),
            subscriptionId = getObject("subscription_id", UUID::class.java),
            amountDue = getBigDecimal("amount_due"),
            currencyCode = getString("currency_code"),
            dueAt = getTimestamp("due_at").toInstant(),
            status = getString("status"),
        )
}
