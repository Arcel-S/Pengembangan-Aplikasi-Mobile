package org.example.project

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.example.project.data.LaporanApi
import org.example.project.data.SumberLaporanOffline
import org.example.project.data.buatClient
import org.example.project.db.DriverFactory
import org.example.project.db.LaporKampusDb
import org.example.project.model.StatusLaporan
import org.example.project.ui.DaftarViewModel
import org.example.project.ui.FormLaporanViewModel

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

    @Test
    fun sumberOfflineMenjagaDataTerakhirSaatServerGagalDanMendukungDrafForm(): Unit = runBlocking {
        val serverOnline = AtomicBoolean(true)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/laporan") { ex ->
            if (!serverOnline.get()) {
                val err = """{"error":"offline simulasi"}""".toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(503, err.size.toLong())
                ex.responseBody.use { it.write(err) }
                return@createContext
            }
            if (ex.requestMethod == "GET") {
                val body = """
                    [
                      {"id":1,"judul":"Proyektor mati","lokasi":"GKU 1 R201","status":"Baru"},
                      {"id":2,"judul":"Keran bocor","lokasi":"Gedung C L1","status":"Selesai","catatan":"Diganti"}
                    ]
                """.trimIndent().toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(200, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            } else if (ex.requestMethod == "POST") {
                val body = """{"id":3,"judul":"Pintu macet","lokasi":"GKU 2 R305","status":"Baru"}""".toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(201, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            }
        }
        server.start()

        val dbFile = File.createTempFile("laporkampus-offline-", ".db")
        dbFile.delete()
        val url = "jdbc:sqlite:${dbFile.absolutePath}"
        val client = buatClient()
        try {
            val api = LaporanApi(client, "http://127.0.0.1:${server.address.port}")

            // Sesi 1 (online): sinkron ke SQLite lalu tutup driver (simulasi tutup aplikasi).
            val d1 = DriverFactory(url).createDriver()
            try {
                val sumber1 = SumberLaporanOffline(LaporKampusDb(d1), api)
                sumber1.segarkan()
            } finally {
                d1.close()
            }

            // Sesi 2 (offline): buka ulang app/DB saat server gagal -> data terakhir di SQLite tetap tampil + banner offline.
            serverOnline.set(false)
            val d2 = DriverFactory(url).createDriver()
            try {
                val sumber2 = SumberLaporanOffline(LaporKampusDb(d2), api)
                val vm = DaftarViewModel(sumber2)
                val job = launch { vm.laporan.collect { } }
                repeat(40) {
                    if (vm.pesan.value != null && vm.laporan.value.size == 2) return@repeat
                    delay(25)
                }
                assertEquals("Offline. Menampilkan data terakhir.", vm.pesan.value)
                assertEquals(listOf(2, 1), vm.laporan.value.map { it.id })
                assertEquals(StatusLaporan.Selesai("Diganti"), vm.laporan.value.first().status)
                job.cancel()

                // Eksperimen Bagian 3 #4: bila urutan dibalik (hapusSemua dulu baru api.semua()), DB jadi kosong;
                // sementara segarkan() yang benar menjaga data lama tetap utuh ketika server gagal.
                assertFailsWith<Exception> { sumber2.segarkan() }
                assertEquals(2, LaporKampusDb(d2).laporanQueries.semua().executeAsList().size)

                // Form draf otomatis tersimpan dengan debounce(500).
                val form1 = FormLaporanViewModel(sumber2)
                form1.ubahJudul("Pintu macet")
                form1.ubahLokasi("GKU 2 R305")
                form1.ubahDeskripsi("Engsel lepas")
                delay(650)

                val drafTersimpan = sumber2.ambilDraf()
                assertNotNull(drafTersimpan)
                assertEquals("Pintu macet", drafTersimpan.judul)

                // Simulasi tutup & buka ulang form: draf lama langsung dipulihkan ke FormLaporanViewModel.
                val form2 = FormLaporanViewModel(sumber2)
                assertEquals("Pintu macet", form2.uiState.value.judul)
                assertEquals("GKU 2 R305", form2.uiState.value.lokasi)
                assertEquals("Engsel lepas", form2.uiState.value.deskripsi)

                // Kirim saat offline gagal -> pesan gagal muncul dan draf tetap tersimpan.
                form2.kirim()
                repeat(40) {
                    if (form2.uiState.value.pesan != null) return@repeat
                    delay(25)
                }
                assertEquals("Server sedang bermasalah. Coba lagi nanti.", form2.uiState.value.pesan)
                assertNotNull(sumber2.ambilDraf())

                // Server pulih -> kirim berhasil -> draf terhapus dari SQLite dan item baru masuk daftar lokal.
                serverOnline.set(true)
                form2.kirim()
                repeat(40) {
                    if (form2.uiState.value.pesan == "Laporan terkirim") return@repeat
                    delay(25)
                }
                assertEquals("Laporan terkirim", form2.uiState.value.pesan)
                delay(650)
                assertNull(sumber2.ambilDraf())
                assertEquals(3, LaporKampusDb(d2).laporanQueries.semua().executeAsList().size)
            } finally {
                d2.close()
            }
        } finally {
            client.close()
            server.stop(0)
            dbFile.delete()
        }
    }

    @Test
    fun eksperimenMembalikUrutanSegarkanMenghapusDatabaseSaatOffline(): Unit = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/laporan") { ex ->
            val err = """{"error":"offline"}""".toByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(500, err.size.toLong())
            ex.responseBody.use { it.write(err) }
        }
        server.start()
        val client = buatClient()
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        try {
            val db = LaporKampusDb(driver)
            val api = LaporanApi(client, "http://127.0.0.1:${server.address.port}")
            db.laporanQueries.simpan(1, "AC mati", "GKU 1", "Baru", null, null)

            // Versi salah (urutan dibalik: hapusSemua sebelum api.semua() tanpa transaction):
            assertFailsWith<Exception> {
                db.laporanQueries.hapusSemua()
                api.semua()
            }
            val jumlahSetelahUrutanTerbalik = db.laporanQueries.semua().executeAsList().size
            println("[Eksperimen segarkan terbalik] jumlah baris DB = $jumlahSetelahUrutanTerbalik")
            assertEquals(0, jumlahSetelahUrutanTerbalik)
        } finally {
            driver.close()
            client.close()
            server.stop(0)
        }
    }
}
