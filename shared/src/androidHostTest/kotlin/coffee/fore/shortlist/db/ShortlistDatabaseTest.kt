package coffee.fore.shortlist.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import coffee.fore.shortlist.domain.ApplicationPlatform
import coffee.fore.shortlist.domain.ApplicationStatus
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Proves the schema + enum column adapters round-trip through a real SQLite
 * engine (in-memory JDBC driver) on the JVM host.
 */
class ShortlistDatabaseTest {

    private lateinit var database: ShortlistDatabase

    @BeforeTest
    fun setUp() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        ShortlistDatabase.Schema.create(driver)
        database = createShortlistDatabase(driver)
    }

    @Test
    fun insertsAndReadsBackJobApplicationWithEnumAdapters() {
        val queries = database.jobApplicationQueries
        queries.insert(
            id = "app-1",
            companyName = "Fore Coffee",
            roleName = "Senior Mobile Engineer",
            platform = ApplicationPlatform.LINKEDIN,
            appliedAt = 1_720_000_000_000L,
            status = ApplicationStatus.APPLIED,
            recruiterId = null,
            jobDescriptionUrl = null,
            notes = null,
            followUpCount = 0L,
            lastFollowUpAt = null,
        )

        val stored = queries.selectAll().executeAsList()
        assertEquals(1, stored.size)
        assertEquals(ApplicationPlatform.LINKEDIN, stored.first().platform)
        assertEquals(ApplicationStatus.APPLIED, stored.first().status)

        queries.updateStatus(status = ApplicationStatus.HR_INTERVIEW, id = "app-1")
        assertEquals(
            ApplicationStatus.HR_INTERVIEW,
            queries.selectById("app-1").executeAsOne().status,
        )
    }
}
