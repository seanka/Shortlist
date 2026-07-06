package com.shortlist.app.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver

/**
 * In-memory database for host tests, with foreign keys enforced to match the
 * platform drivers (SET NULL / CASCADE behavior under test).
 */
internal fun createTestDatabase(): ShortlistDatabase {
    val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
    ShortlistDatabase.Schema.create(driver)
    driver.execute(null, "PRAGMA foreign_keys=ON;", 0)
    return createShortlistDatabase(driver)
}
