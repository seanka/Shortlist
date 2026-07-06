package com.shortlist.app.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.shortlist.app.db.ShortlistDatabase
import com.shortlist.app.domain.ApplicationStatus
import com.shortlist.app.domain.JobApplication
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightApplicationRepository(
    database: ShortlistDatabase,
    private val ioContext: CoroutineContext = ioDispatcher,
) : ApplicationRepository {

    private val queries = database.jobApplicationQueries

    override fun observeAll(): Flow<List<JobApplication>> =
        queries.selectAll().asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override fun observeByStatus(status: ApplicationStatus): Flow<List<JobApplication>> =
        queries.selectByStatus(status).asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun getById(id: String): JobApplication? = withContext(ioContext) {
        queries.selectById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun add(application: JobApplication): Unit = withContext(ioContext) {
        queries.insert(
            id = application.id,
            companyName = application.companyName,
            roleName = application.roleName,
            platform = application.platform,
            appliedAt = application.appliedAt,
            status = application.status,
            recruiterId = application.recruiterId,
            jobDescriptionUrl = application.jobDescriptionUrl,
            notes = application.notes,
            followUpCount = application.followUpCount.toLong(),
            lastFollowUpAt = application.lastFollowUpAt,
        )
    }

    override suspend fun update(application: JobApplication): Unit = withContext(ioContext) {
        queries.update(
            companyName = application.companyName,
            roleName = application.roleName,
            platform = application.platform,
            appliedAt = application.appliedAt,
            status = application.status,
            recruiterId = application.recruiterId,
            jobDescriptionUrl = application.jobDescriptionUrl,
            notes = application.notes,
            followUpCount = application.followUpCount.toLong(),
            lastFollowUpAt = application.lastFollowUpAt,
            id = application.id,
        )
    }

    override suspend fun updateStatus(id: String, status: ApplicationStatus): Unit =
        withContext(ioContext) {
            queries.updateStatus(status = status, id = id)
        }

    override suspend fun delete(id: String): Unit = withContext(ioContext) {
        queries.deleteById(id)
    }
}
