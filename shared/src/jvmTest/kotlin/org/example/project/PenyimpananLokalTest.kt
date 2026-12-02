package org.example.project

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import org.example.project.db.DriverFactory
import org.example.project.db.LaporKampusDb

class PenyimpananLokalTest {

    @Test
    fun simpanDuaKaliLaluExecuteAsListDanCetakHasilnya() {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        try {
            val db = LaporKampusDb(driver)
            val q = db.laporanQueries
            q.simpan(7, "AC mati", "GKU 1 R201", "Diproses", "Pak Joko", null)
            q.simpan(8, "Kursi patah", "GKU 2 R305", "Baru", null, null)

            val semua = q.semua().executeAsList()
            semua.forEach { baris ->
                println("[SQLDelight] $baris")
            }
            assertEquals(listOf(8L, 7L), semua.map { it.id })
            assertEquals("Pak Joko", q.byId(7).executeAsOneOrNull()?.petugas)
        } finally {
            driver.close()
        }
    }

    @Test
    fun driverJvmBerkasBertahanSaatDibukaUlang() {
        val dbFile = File.createTempFile("laporkampus-test-", ".db")
        dbFile.delete()
        try {
            val url = "jdbc:sqlite:${dbFile.absolutePath}"
            val d1 = DriverFactory(url).createDriver()
            try {
                LaporKampusDb(d1).laporanQueries.simpan(1, "Proyektor mati", "GKU 1", "Baru", null, null)
            } finally {
                d1.close()
            }

            val d2 = DriverFactory(url).createDriver()
            try {
                val hasil = LaporKampusDb(d2).laporanQueries.semua().executeAsList()
                assertEquals(1, hasil.size)
                assertEquals("Proyektor mati", hasil.first().judul)
            } finally {
                d2.close()
            }
        } finally {
            dbFile.delete()
        }
    }
}
