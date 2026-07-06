package com.shortlist.app.repository

import com.shortlist.app.domain.FollowUpLog
import com.shortlist.app.domain.FollowUpRule
import kotlinx.coroutines.flow.Flow

/**
 * CRUD access to follow-up data: the [FollowUpLog] history per application
 * and the user-configurable [FollowUpRule] thresholds consumed by the
 * FollowUpRuleEngine (Phase 3).
 *
 * Logs for an application are removed automatically when the application is
 * deleted (schema `ON DELETE CASCADE`).
 */
interface FollowUpRepository {
    fun observeAllLogs(): Flow<List<FollowUpLog>>
    fun observeLogsForApplication(applicationId: String): Flow<List<FollowUpLog>>
    suspend fun addLog(log: FollowUpLog)
    suspend fun deleteLog(id: String)

    /** Rules ordered by ascending [FollowUpRule.daysSinceLastActivity]. */
    fun observeRules(): Flow<List<FollowUpRule>>

    /** Enabled rules only, same ordering as [observeRules]. */
    fun observeEnabledRules(): Flow<List<FollowUpRule>>
    suspend fun addRule(rule: FollowUpRule)
    suspend fun updateRule(rule: FollowUpRule)
    suspend fun deleteRule(id: String)
}
