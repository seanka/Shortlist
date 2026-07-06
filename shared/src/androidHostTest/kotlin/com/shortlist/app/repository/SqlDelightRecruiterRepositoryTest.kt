package com.shortlist.app.repository

import com.shortlist.app.db.createTestDatabase
import com.shortlist.app.domain.ApplicationPlatform
import com.shortlist.app.domain.ApplicationStatus
import com.shortlist.app.domain.JobApplication
import com.shortlist.app.domain.Recruiter
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightRecruiterRepositoryTest {

    private lateinit var repository: RecruiterRepository
    private lateinit var applications: ApplicationRepository

    @BeforeTest
    fun setUp() {
        val database = createTestDatabase()
        repository = SqlDelightRecruiterRepository(database)
        applications = SqlDelightApplicationRepository(database)
    }

    private fun recruiter(id: String = "rec-1", name: String = "Alya") = Recruiter(
        id = id,
        name = name,
        company = "Acme Corp",
        email = "alya@example.com",
        linkedInUrl = "https://linkedin.com/in/alya",
        notes = "Very responsive",
    )

    @Test
    fun addAndGetByIdRoundTripsAllFields() = runTest {
        val rec = recruiter()
        repository.add(rec)
        assertEquals(rec, repository.getById(rec.id))
    }

    @Test
    fun getByIdReturnsNullForUnknownId() = runTest {
        assertNull(repository.getById("nope"))
    }

    @Test
    fun observeAllOrdersByNameAndReflectsMutations() = runTest {
        repository.add(recruiter(id = "rec-z", name = "Zara"))
        repository.add(recruiter(id = "rec-a", name = "Alya"))
        assertEquals(listOf("Alya", "Zara"), repository.observeAll().first().map { it.name })

        repository.delete("rec-z")
        assertEquals(listOf("Alya"), repository.observeAll().first().map { it.name })
    }

    @Test
    fun updateReplacesEveryMutableField() = runTest {
        repository.add(recruiter())

        val updated = recruiter().copy(
            name = "Alya Putri",
            company = "Globex",
            email = null,
            linkedInUrl = null,
            notes = null,
        )
        repository.update(updated)

        assertEquals(updated, repository.getById(updated.id))
    }

    @Test
    fun deletingRecruiterNullsOutApplicationReference() = runTest {
        val rec = recruiter()
        repository.add(rec)
        applications.add(
            JobApplication(
                id = "app-1",
                companyName = "Acme Corp",
                roleName = "Senior Mobile Engineer",
                platform = ApplicationPlatform.REFERRAL,
                appliedAt = 1_720_000_000_000L,
                status = ApplicationStatus.APPLIED,
                recruiterId = rec.id,
            ),
        )

        repository.delete(rec.id)

        assertNull(applications.getById("app-1")?.recruiterId)
    }
}
