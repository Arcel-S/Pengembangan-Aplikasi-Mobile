package org.example.project.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.util.Properties

/** Driver SQLite JVM/Desktop persisten di berkas `laporkampus.db` dengan inisialisasi skema otomatis. */
actual class DriverFactory(private val url: String = "jdbc:sqlite:laporkampus.db") {
    actual fun createDriver(): SqlDriver =
        JdbcSqliteDriver(url, Properties(), LaporKampusDb.Schema)
}
