package com.shortlist.app.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.shortlist.app.db.ShortlistDatabase
import com.shortlist.app.domain.Recruiter
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightRecruiterRepository(
    database: ShortlistDatabase,
    private val ioContext: CoroutineContext = ioDispatcher,
) : RecruiterRepository {

    private val queries = database.recruiterQueries

    override fun observeAll(): Flow<List<Recruiter>> =
        queries.selectAll().asFlow().mapToList(ioContext)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun getById(id: String): Recruiter? = withContext(ioContext) {
        queries.selectById(id).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun add(recruiter: Recruiter): Unit = withContext(ioContext) {
        queries.insert(
            id = recruiter.id,
            name = recruiter.name,
            company = recruiter.company,
            email = recruiter.email,
            linkedInUrl = recruiter.linkedInUrl,
            notes = recruiter.notes,
        )
    }

    override suspend fun update(recruiter: Recruiter): Unit = withContext(ioContext) {
        queries.update(
            name = recruiter.name,
            company = recruiter.company,
            email = recruiter.email,
            linkedInUrl = recruiter.linkedInUrl,
            notes = recruiter.notes,
            id = recruiter.id,
        )
    }

    override suspend fun delete(id: String): Unit = withContext(ioContext) {
        queries.deleteById(id)
    }
}
