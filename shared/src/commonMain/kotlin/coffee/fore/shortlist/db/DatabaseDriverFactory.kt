package coffee.fore.shortlist.db

import app.cash.sqldelight.db.SqlDriver

/**
 * Creates the platform SQL driver that backs [ShortlistDatabase].
 *
 * The `actual` on Android requires a `Context`; on iOS it takes no arguments.
 * Each platform constructs this and hands it down; Phase 2 wires it through DI.
 */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
