package org.example.project.db

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver

/** Driver SQLite Android memakai berkas database `laporkampus.db`. */
actual class DriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(LaporKampusDb.Schema, context, "laporkampus.db")
}
