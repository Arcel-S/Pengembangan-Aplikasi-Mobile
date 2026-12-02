package org.example.project

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.sun.net.httpserver.HttpServer
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.example.project.data.LaporanApi
import org.example.project.data.LaporanDto
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporanJaringan
import org.example.project.data.SumberLaporanOffline
import org.example.project.data.artiStatus
import org.example.project.data.buatClient
import org.example.project.data.keLaporan
import org.example.project.data.pesanUntuk
import org.example.project.db.LaporKampusDb
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan
import org.example.project.ui.DaftarViewModel
import org.example.project.ui.FormLaporanViewModel

class NetworkingDanKtorTest {

    @Test
    fun artiStatusMenangani2xx3xx4xx5xx() {
        assertEquals("berhasil", artiStatus(200))
        assertEquals("berhasil", artiStatus(201))
        assertEquals("pengalihan", artiStatus(301))
        assertEquals("pengalihan", artiStatus(302))
        assertEquals("permintaan kita keliru", artiStatus(404))
        assertEquals("server bermasalah", artiStatus(503))
        assertEquals("lainnya", artiStatus(100))
    }

    @Test
    fun laporanDtoMappingDanEksperimenIgnoreUnknownKeys() {
        val jsonDenganFieldAsing = """
            {
              "id": 7,
              "judul": "AC mati",
              "lokasi": "GKU 1 R201",
              "status": "Diproses",
              "petugas": "Pak Joko",
              "dibuatPada": "2026-10-05"
            }
        """.trimIndent()

        // Saat ignoreUnknownKeys = false, kunci "dibuatPada" melempar SerializationException.
        val ketat = Json { ignoreUnknownKeys = false }
        val ex = assertFailsWith<SerializationException> {
            ketat.decodeFromString<LaporanDto>(jsonDenganFieldAsing)
        }
        assertTrue(ex.message.orEmpty().contains("dibuatPada"))

        // Saat ignoreUnknownKeys = true, objek berhasil dibaca dan dikonversi ke domain Laporan.
        val toleran = Json { ignoreUnknownKeys = true }
        val dto = toleran.decodeFromString<LaporanDto>(jsonDenganFieldAsing)
        val laporan = dto.keLaporan()
        assertEquals(StatusLaporan.Diproses("Pak Joko"), laporan.status)

        val statusAsing = LaporanDto(8, "Lampu redup", "Lab A", "ArsipLama").keLaporan()
        assertEquals(StatusLaporan.Baru, statusAsing.status)
    }

    @Test
    fun sumberJaringanDanPesanUntukDenganServerHttpNyata(): Unit = runBlocking {
        val modeServer = AtomicBoolean(false)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/laporan") { ex ->
            if (!modeServer.get()) {
                val body = """{"error":"gangguan sementara"}""".toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(500, body.size.toLong())
                ex.responseBody.use { it.write(body) }
                return@createContext
            }
            if (ex.requestMethod == "GET" && ex.requestURI.path == "/laporan") {
                val body = """[{"id":1,"judul":"Proyektor mati","lokasi":"GKU 1","status":"Baru","dibuatPada":"2026-10-05"}]""".toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(200, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            } else if (ex.requestMethod == "POST") {
                val body = """{"id":2,"judul":"AC Bocor","lokasi":"Lab. IOT","status":"Baru"}""".toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(201, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            } else {
                val body = """{"error":"tidak ada"}""".toByteArray()
                ex.responseHeaders.add("Content-Type", "application/json")
                ex.sendResponseHeaders(404, body.size.toLong())
                ex.responseBody.use { it.write(body) }
            }
        }
        server.start()
        val client: HttpClient = buatClient()
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        try {
            val baseUrl = "http://127.0.0.1:${server.address.port}"
            val api = LaporanApi(client, baseUrl)
            val sumberJaringan = SumberLaporanJaringan(api)
            val sumberOffline = SumberLaporanOffline(LaporKampusDb(driver), api)

            // 1. Server balas 500 -> DaftarViewModel tetap membaca DB dan menaikkan banner offline.
            val listVm = DaftarViewModel(sumberOffline)
            val collectJob = launch { listVm.laporan.collect { } }
            repeat(40) {
                if (listVm.pesan.value != null) return@repeat
                delay(25)
            }
            assertEquals("Offline. Menampilkan data terakhir.", listVm.pesan.value)
            assertEquals(emptyList(), listVm.laporan.value)

            // 2. Pulih -> segarkan() menulis 1 laporan ke SQLite dan membersihkan pesan error.
            modeServer.set(true)
            listVm.segarkan()
            repeat(40) {
                if (listVm.pesan.value == null && listVm.laporan.value.isNotEmpty()) return@repeat
                delay(25)
            }
            assertNull(listVm.pesan.value)
            assertEquals(listOf("Proyektor mati"), listVm.laporan.value.map { it.judul })
            collectJob.cancel()

            // 3. 404 diterjemahkan oleh pesanUntuk menjadi "Laporan tidak ditemukan."
            val err404 = assertFailsWith<Exception> { sumberJaringan.ambil(999) }
            assertEquals("Laporan tidak ditemukan.", pesanUntuk(err404))

            // 4. Kirim form melalui SumberLaporanJaringan -> pesan tepat "Laporan terkirim" dan id dari server.
            val formVm = FormLaporanViewModel(sumberJaringan)
            formVm.ubahJudul("AC Bocor")
            formVm.ubahLokasi("Lab. IOT")
            formVm.kirim()
            repeat(40) {
                if (formVm.uiState.value.pesan != null) return@repeat
                delay(25)
            }
            assertEquals("Laporan terkirim", formVm.uiState.value.pesan)
            assertEquals(2, formVm.uiState.value.idTerkirim)
        } finally {
            driver.close()
            client.close()
            server.stop(0)
        }
    }

    @Test
    fun daftarViewModelKosongSaatServerKosongDanFormMenahanInputSaatGagal(): Unit = runBlocking {
        val serverKosong = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        serverKosong.createContext("/laporan") { ex ->
            val body = "[]".toByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(200, body.size.toLong())
            ex.responseBody.use { it.write(body) }
        }
        serverKosong.start()
        val client = buatClient()
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        LaporKampusDb.Schema.create(driver)
        try {
            val api = LaporanApi(client, "http://127.0.0.1:${serverKosong.address.port}")
            val vmDaftar = DaftarViewModel(SumberLaporanOffline(LaporKampusDb(driver), api))
            repeat(40) {
                if (!vmDaftar.menyegarkan.value && vmDaftar.pesan.value == null) return@repeat
                delay(25)
            }
            assertEquals(emptyList(), vmDaftar.laporan.value)
            assertNull(vmDaftar.pesan.value)
        } finally {
            driver.close()
            client.close()
            serverKosong.stop(0)
        }

        val sumberGagalKirim = object : Sumber<Laporan> {
            override suspend fun semua(): List<Laporan> = emptyList()
            override suspend fun ambil(id: Int): Laporan = error("tidak ada")
            override fun pantau(id: Int): Flow<Laporan> = flow {}
            override suspend fun kirim(baru: Laporan): Laporan =
                throw HttpRequestTimeoutException("http://127.0.0.1/laporan", 10_000L)
        }

        val vmForm = FormLaporanViewModel(sumberGagalKirim)
        vmForm.ubahJudul("Lampu Lab Padam")
        vmForm.ubahLokasi("Lab. IOT")
        vmForm.kirim()
        repeat(40) {
            if (vmForm.uiState.value.pesan != null) return@repeat
            delay(25)
        }
        assertEquals("Server terlalu lama menjawab. Coba lagi.", vmForm.uiState.value.pesan)
        assertEquals("Lampu Lab Padam", vmForm.uiState.value.judul)
        assertEquals("Lab. IOT", vmForm.uiState.value.lokasi)
    }
}
