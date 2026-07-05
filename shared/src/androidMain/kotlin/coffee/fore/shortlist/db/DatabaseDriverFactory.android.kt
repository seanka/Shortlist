package coffee.fore.shortlist.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = ShortlistDatabase.Schema,
            context = context,
            name = SHORTLIST_DB_FILE_NAME,
        )
}
