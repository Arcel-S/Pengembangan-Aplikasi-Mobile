package org.example.project.db

import app.cash.sqldelight.db.SqlDriver

/** Factory per platform untuk menyediakan [SqlDriver] SQLite LaporKampus. */
expect class DriverFactory {
    fun createDriver(): SqlDriver
}
