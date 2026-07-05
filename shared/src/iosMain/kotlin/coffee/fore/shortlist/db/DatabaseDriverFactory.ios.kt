package coffee.fore.shortlist.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = ShortlistDatabase.Schema,
            name = SHORTLIST_DB_FILE_NAME,
        )
}
