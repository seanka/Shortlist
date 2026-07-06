package com.shortlist.app.repository

import com.shortlist.app.domain.ApplicationStatus
import com.shortlist.app.domain.JobApplication
import kotlinx.coroutines.flow.Flow

/**
 * CRUD access to [JobApplication]s. The local database is the single source
 * of truth; `observe*` flows re-emit whenever the underlying table changes.
 */
interface ApplicationRepository {
    fun observeAll(): Flow<List<JobApplication>>
    fun observeByStatus(status: ApplicationStatus): Flow<List<JobApplication>>
    suspend fun getById(id: String): JobApplication?
    suspend fun add(application: JobApplication)
    suspend fun update(application: JobApplication)
    suspend fun updateStatus(id: String, status: ApplicationStatus)
    suspend fun delete(id: String)
}
