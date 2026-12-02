package org.example.project.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver

/** Driver SQLite iOS/Native memakai berkas database `laporkampus.db`. */
actual class DriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(LaporKampusDb.Schema, "laporkampus.db")
}
