package com.shortlist.app.repository

import com.shortlist.app.domain.Recruiter
import kotlinx.coroutines.flow.Flow

/**
 * CRUD access to [Recruiter]s. Deleting a recruiter nulls out
 * `JobApplication.recruiterId` on any application that referenced them
 * (enforced by the schema's `ON DELETE SET NULL`).
 */
interface RecruiterRepository {
    fun observeAll(): Flow<List<Recruiter>>
    suspend fun getById(id: String): Recruiter?
    suspend fun add(recruiter: Recruiter)
    suspend fun update(recruiter: Recruiter)
    suspend fun delete(id: String)
}
