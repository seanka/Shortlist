package com.shortlist.app.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.shortlist.app.db.ShortlistDatabase
import com.shortlist.app.domain.FollowUpLog
import com.shortlist.app.domain.FollowUpRule
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightFollowUpRepository(
    database: ShortlistDatabase,
    private val ioContext: CoroutineContext = ioDispatcher,
) : FollowUpRepository {

    private val logQueries = database.followUpLogQueries
    private val ruleQueries = database.followUpRuleQueries

    override fun observeAllLogs(): Flow<List<FollowUpLog>> =
        logQueries.selectAll().asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observeLogsForApplication(applicationId: String): Flow<List<FollowUpLog>> =
        logQueries.selectForApplication(applicationId).asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun addLog(log: FollowUpLog): Unit = withContext(ioContext) {
        logQueries.insert(
            id = log.id,
            applicationId = log.applicationId,
            sentAt = log.sentAt,
            channel = log.channel,
            message = log.message,
            aiGenerated = log.aiGenerated.toDbLong(),
        )
    }

    override suspend fun deleteLog(id: String): Unit = withContext(ioContext) {
        logQueries.deleteById(id)
    }

    override fun observeRules(): Flow<List<FollowUpRule>> =
        ruleQueries.selectAll().asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observeEnabledRules(): Flow<List<FollowUpRule>> =
        ruleQueries.selectEnabled().asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun addRule(rule: FollowUpRule): Unit = withContext(ioContext) {
        ruleQueries.insert(
            id = rule.id,
            daysSinceLastActivity = rule.daysSinceLastActivity.toLong(),
            urgency = rule.urgency,
            enabled = rule.enabled.toDbLong(),
        )
    }

    override suspend fun updateRule(rule: FollowUpRule): Unit = withContext(ioContext) {
        ruleQueries.update(
            daysSinceLastActivity = rule.daysSinceLastActivity.toLong(),
            urgency = rule.urgency,
            enabled = rule.enabled.toDbLong(),
            id = rule.id,
        )
    }

    override suspend fun deleteRule(id: String): Unit = withContext(ioContext) {
        ruleQueries.deleteById(id)
    }
}
