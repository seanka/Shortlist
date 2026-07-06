package com.shortlist.app.db

import app.cash.sqldelight.db.SqlDriver

/**
 * Creates the platform SQL driver that backs [ShortlistDatabase].
 *
 * The `actual` on Android requires a `Context`; on iOS it takes no arguments.
 * Both actuals enable SQLite foreign-key enforcement, matching the host-test
 * driver. Each platform constructs this and hands it down; DI wiring comes
 * with the ViewModels in Phase 4.
 */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
