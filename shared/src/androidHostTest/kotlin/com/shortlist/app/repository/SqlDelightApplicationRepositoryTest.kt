package com.shortlist.app.repository

import com.shortlist.app.db.createTestDatabase
import com.shortlist.app.domain.ApplicationPlatform
import com.shortlist.app.domain.ApplicationStatus
import com.shortlist.app.domain.JobApplication
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightApplicationRepositoryTest {

    private lateinit var repository: ApplicationRepository

    @BeforeTest
    fun setUp() {
        repository = SqlDelightApplicationRepository(createTestDatabase())
    }

    private fun application(
        id: String = "app-1",
        appliedAt: Long = 1_720_000_000_000L,
        status: ApplicationStatus = ApplicationStatus.APPLIED,
    ) = JobApplication(
        id = id,
        companyName = "Acme Corp",
        roleName = "Senior Mobile Engineer",
        platform = ApplicationPlatform.LINKEDIN,
        appliedAt = appliedAt,
        status = status,
    )

    @Test
    fun addAndGetByIdRoundTripsAllFields() = runTest {
        val app = application().copy(
            jobDescriptionUrl = "https://example.com/jd",
            notes = "Referred by a former colleague",
            followUpCount = 2,
            lastFollowUpAt = 1_721_000_000_000L,
        )
        repository.add(app)

        assertEquals(app, repository.getById(app.id))
    }

    @Test
    fun getByIdReturnsNullForUnknownId() = runTest {
        assertNull(repository.getById("nope"))
    }

    @Test
    fun observeAllOrdersByAppliedAtDescendingAndReflectsMutations() = runTest {
        assertEquals(emptyList(), repository.observeAll().first())

        val older = application(id = "app-old", appliedAt = 1_000L)
        val newer = application(id = "app-new", appliedAt = 2_000L)
        repository.add(older)
        repository.add(newer)
        assertEquals(listOf(newer, older), repository.observeAll().first())

        repository.delete(older.id)
        assertEquals(listOf(newer), repository.observeAll().first())
    }

    @Test
    fun observeByStatusFiltersToRequestedStatus() = runTest {
        repository.add(application(id = "app-applied", status = ApplicationStatus.APPLIED))
        repository.add(application(id = "app-offer", status = ApplicationStatus.OFFER))

        val offers = repository.observeByStatus(ApplicationStatus.OFFER).first()
        assertEquals(listOf("app-offer"), offers.map { it.id })
    }

    @Test
    fun updateReplacesEveryMutableField() = runTest {
        repository.add(application())

        val updated = application().copy(
            companyName = "Globex",
            roleName = "Staff Engineer",
            platform = ApplicationPlatform.REFERRAL,
            status = ApplicationStatus.USER_INTERVIEW,
            notes = "Second round scheduled",
            followUpCount = 3,
            lastFollowUpAt = 1_722_000_000_000L,
        )
        repository.update(updated)

        assertEquals(updated, repository.getById(updated.id))
    }

    @Test
    fun updateStatusOnlyTouchesStatus() = runTest {
        val app = application().copy(notes = "keep me")
        repository.add(app)

        repository.updateStatus(app.id, ApplicationStatus.HR_INTERVIEW)

        assertEquals(
            app.copy(status = ApplicationStatus.HR_INTERVIEW),
            repository.getById(app.id),
        )
    }
}
