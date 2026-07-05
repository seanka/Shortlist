package coffee.fore.shortlist.db

import app.cash.sqldelight.EnumColumnAdapter
import app.cash.sqldelight.db.SqlDriver
import coffee.fore.shortlist.domain.ApplicationPlatform
import coffee.fore.shortlist.domain.ApplicationStatus
import coffee.fore.shortlist.domain.FollowUpChannel
import coffee.fore.shortlist.domain.FollowUpUrgency

/** Filename of the on-device SQLite database. */
const val SHORTLIST_DB_FILE_NAME: String = "shortlist.db"

/**
 * Builds [ShortlistDatabase] with the enum column adapters wired in. Enum
 * columns are stored by their `name` via [EnumColumnAdapter]. Shared by the
 * apps (real platform drivers) and by tests (in-memory JDBC driver), so the
 * adapter wiring lives in exactly one place.
 */
fun createShortlistDatabase(driver: SqlDriver): ShortlistDatabase =
    ShortlistDatabase(
        driver = driver,
        JobApplicationAdapter = JobApplication.Adapter(
            platformAdapter = EnumColumnAdapter<ApplicationPlatform>(),
            statusAdapter = EnumColumnAdapter<ApplicationStatus>(),
        ),
        FollowUpLogAdapter = FollowUpLog.Adapter(
            channelAdapter = EnumColumnAdapter<FollowUpChannel>(),
        ),
        FollowUpRuleAdapter = FollowUpRule.Adapter(
            urgencyAdapter = EnumColumnAdapter<FollowUpUrgency>(),
        ),
    )
