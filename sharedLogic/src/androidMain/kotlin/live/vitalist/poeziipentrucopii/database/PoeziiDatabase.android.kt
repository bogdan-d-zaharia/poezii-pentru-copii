package live.vitalist.poeziipentrucopii.database

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

internal fun createPoeziiDatabase(context: Context): PoeziiDatabase {
    val schema = PoeziiDatabase.Schema.synchronous()
    val driver = AndroidSqliteDriver(
        schema = schema,
        context = context.applicationContext,
        name = "poezii.db",
        callback = object : AndroidSqliteDriver.Callback(schema) {
            override fun onConfigure(db: SupportSQLiteDatabase) {
                db.setForeignKeyConstraintsEnabled(true)
            }
        },
    )
    return PoeziiDatabase(driver)
}
