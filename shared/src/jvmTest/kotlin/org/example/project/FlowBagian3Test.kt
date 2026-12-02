package org.example.project

import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.example.project.data.SumberLaporanPalsu
import org.example.project.data.muatAman
import org.example.project.data.pantauStatus
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan
import org.example.project.model.label

class FlowBagian3Test {
    @Test
    fun langkah8DanTugas1_coldFlowDanCollectDuaKali() = runBlocking {
        val aliran = pantauStatus(7)
        val jejak = mutableListOf<String>()
        val statusTerkumpul = mutableListOf<String>()

        jejak.add("Sebelum collect")
        val waktuMs = measureTimeMillis {
            aliran.collect { status ->
                val teks = "Status: ${status.label()}"
                println("Collect #1 -> $teks")
                jejak.add(teks)
                statusTerkumpul.add(status.label())
            }
            jejak.add("Sesudah collect #1")

            aliran.collect { status ->
                val teks = "Status: ${status.label()}"
                println("Collect #2 -> $teks")
                jejak.add(teks)
                statusTerkumpul.add(status.label())
            }
            jejak.add("Sesudah collect #2")
        }

        println("Cold flow collect 2x berurutan: $waktuMs ms, total emisi: ${statusTerkumpul.size}")

        val diharapkanPerPutaran = listOf(
            "Menunggu petugas",
            "Ditangani Pak Joko",
            "Selesai: Lampu proyektor diganti",
        )
        assertEquals(diharapkanPerPutaran + diharapkanPerPutaran, statusTerkumpul)
        assertEquals(
            listOf(
                "Sebelum collect",
                "Status: Menunggu petugas",
                "Status: Ditangani Pak Joko",
                "Status: Selesai: Lampu proyektor diganti",
                "Sesudah collect #1",
                "Status: Menunggu petugas",
                "Status: Ditangani Pak Joko",
                "Status: Selesai: Lampu proyektor diganti",
                "Sesudah collect #2",
            ),
            jejak,
        )
        assertTrue(waktuMs >= 6800, "Waktu collect 2x terlalu cepat: $waktuMs ms")
    }

    @Test
    fun langkah9DanTugas2_filterMapOnEachDanPerbaikanSetelahMap() = runBlocking {
        val keluaranUrutanVideo = mutableListOf<String>()
        pantauStatus(7)
            .filter { it !is StatusLaporan.Baru }
            .map { it.label() }
            .onEach {
                val log = "Log: $it"
                println(log)
                keluaranUrutanVideo.add(log)
            }
            .collect {
                val notif = "Notifikasi: $it"
                println(notif)
                keluaranUrutanVideo.add(notif)
            }

        assertEquals(
            listOf(
                "Log: Ditangani Pak Joko",
                "Notifikasi: Ditangani Pak Joko",
                "Log: Selesai: Lampu proyektor diganti",
                "Notifikasi: Selesai: Lampu proyektor diganti",
            ),
            keluaranUrutanVideo,
        )

        val hasilFilterString = mutableListOf<String>()
        pantauStatus(7)
            .map { it.label() }
            .filter { it != "Menunggu petugas" }
            .collect { hasilFilterString.add(it) }

        assertEquals(
            listOf("Ditangani Pak Joko", "Selesai: Lampu proyektor diganti"),
            hasilFilterString,
        )
    }

    @Test
    fun tugas3_sumberLaporanPalsuPantauTigaStatus() = runBlocking {
        val sumber = SumberLaporanPalsu()
        val hasil = mutableListOf<Laporan>()

        sumber.pantau(7).collect { hasil.add(it) }

        assertEquals(
            listOf(
                Laporan(7, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Baru),
                Laporan(7, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Diproses("Pak Joko")),
                Laporan(
                    7,
                    "Proyektor mati",
                    "GKU 1 R201",
                    null,
                    StatusLaporan.Selesai("Lampu proyektor diganti"),
                ),
            ),
            hasil,
        )
    }

    @Test
    fun langkah10_muatAmanPembatalanDanFlowCatch() = runBlocking {
        assertEquals("#7 Proyektor mati, GKU 1 R201", muatAman(7))
        assertEquals("Gagal memuat laporan #0", muatAman(0))

        var pembatalanTerlempar = false
        var hasilSetelahBatal: String? = null
        val job = launch {
            try {
                hasilSetelahBatal = muatAman(7)
            } catch (e: CancellationException) {
                pembatalanTerlempar = true
                throw e
            }
        }
        delay(200)
        job.cancelAndJoin()
        assertTrue(pembatalanTerlempar)
        assertTrue(job.isCancelled)
        assertNull(hasilSetelahBatal)

        val hasilCatch = mutableListOf<String>()
        pantauStatus(7)
            .onEach { if (it is StatusLaporan.Selesai) error("koneksi putus") }
            .map { it.label() }
            .catch { emit("Status tidak bisa dimuat") }
            .collect {
                println("Flow catch -> $it")
                hasilCatch.add(it)
            }

        assertEquals(
            listOf("Menunggu petugas", "Ditangani Pak Joko", "Status tidak bisa dimuat"),
            hasilCatch,
        )
    }
}
