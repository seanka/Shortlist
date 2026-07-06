package com.shortlist.app.repository

import com.shortlist.app.db.createTestDatabase
import com.shortlist.app.domain.ApplicationPlatform
import com.shortlist.app.domain.ApplicationStatus
import com.shortlist.app.domain.FollowUpChannel
import com.shortlist.app.domain.FollowUpLog
import com.shortlist.app.domain.FollowUpRule
import com.shortlist.app.domain.FollowUpUrgency
import com.shortlist.app.domain.JobApplication
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class SqlDelightFollowUpRepositoryTest {

    private lateinit var repository: FollowUpRepository
    private lateinit var applications: ApplicationRepository

    @BeforeTest
    fun setUp() {
        val database = createTestDatabase()
        repository = SqlDelightFollowUpRepository(database)
        applications = SqlDelightApplicationRepository(database)
    }

    private suspend fun addApplication(id: String) {
        applications.add(
            JobApplication(
                id = id,
                companyName = "Acme Corp",
                roleName = "Senior Mobile Engineer",
                platform = ApplicationPlatform.LINKEDIN,
                appliedAt = 1_720_000_000_000L,
                status = ApplicationStatus.APPLIED,
            ),
        )
    }

    private fun log(
        id: String = "log-1",
        applicationId: String = "app-1",
        sentAt: Long = 1_721_000_000_000L,
    ) = FollowUpLog(
        id = id,
        applicationId = applicationId,
        sentAt = sentAt,
        channel = FollowUpChannel.EMAIL,
        message = "Just checking in",
        aiGenerated = true,
    )

    @Test
    fun addLogRoundTripsIncludingAiGeneratedBoolean() = runTest {
        addApplication("app-1")
        val entry = log()
        repository.addLog(entry)

        assertEquals(listOf(entry), repository.observeAllLogs().first())
    }

    @Test
    fun observeLogsForApplicationFiltersAndOrdersNewestFirst() = runTest {
        addApplication("app-1")
        addApplication("app-2")
        val first = log(id = "log-1", applicationId = "app-1", sentAt = 1_000L)
        val second = log(id = "log-2", applicationId = "app-1", sentAt = 2_000L)
        val other = log(id = "log-3", applicationId = "app-2")
        repository.addLog(first)
        repository.addLog(second)
        repository.addLog(other)

        assertEquals(
            listOf(second, first),
            repository.observeLogsForApplication("app-1").first(),
        )
    }

    @Test
    fun deleteLogRemovesOnlyThatEntry() = runTest {
        addApplication("app-1")
        repository.addLog(log(id = "log-1"))
        repository.addLog(log(id = "log-2"))

        repository.deleteLog("log-1")

        assertEquals(listOf("log-2"), repository.observeAllLogs().first().map { it.id })
    }

    @Test
    fun deletingApplicationCascadesItsLogs() = runTest {
        addApplication("app-1")
        repository.addLog(log())

        applications.delete("app-1")

        assertEquals(emptyList(), repository.observeAllLogs().first())
    }

    @Test
    fun rulesRoundTripAndOrderByThreshold() = runTest {
        val ghosted = FollowUpRule("rule-21", 21, FollowUpUrgency.GHOSTED_CANDIDATE)
        val nudge = FollowUpRule("rule-7", 7, FollowUpUrgency.NUDGE)
        val second = FollowUpRule("rule-14", 14, FollowUpUrgency.SECOND_FOLLOW_UP)
        repository.addRule(ghosted)
        repository.addRule(nudge)
        repository.addRule(second)

        assertEquals(listOf(nudge, second, ghosted), repository.observeRules().first())
    }

    @Test
    fun observeEnabledRulesExcludesDisabled() = runTest {
        repository.addRule(FollowUpRule("rule-7", 7, FollowUpUrgency.NUDGE))
        repository.addRule(FollowUpRule("rule-14", 14, FollowUpUrgency.SECOND_FOLLOW_UP, enabled = false))

        assertEquals(
            listOf("rule-7"),
            repository.observeEnabledRules().first().map { it.id },
        )
    }

    @Test
    fun updateRuleChangesThresholdUrgencyAndEnabled() = runTest {
        repository.addRule(FollowUpRule("rule-7", 7, FollowUpUrgency.NUDGE))

        val updated = FollowUpRule("rule-7", 10, FollowUpUrgency.SECOND_FOLLOW_UP, enabled = false)
        repository.updateRule(updated)

        assertEquals(listOf(updated), repository.observeRules().first())
    }

    @Test
    fun deleteRuleRemovesIt() = runTest {
        repository.addRule(FollowUpRule("rule-7", 7, FollowUpUrgency.NUDGE))

        repository.deleteRule("rule-7")

        assertEquals(emptyList(), repository.observeRules().first())
    }
}
