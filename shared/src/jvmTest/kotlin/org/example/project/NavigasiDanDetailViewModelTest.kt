package org.example.project

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.example.project.data.PenyimpananLaporan
import org.example.project.model.StatusLaporan
import org.example.project.ui.DetailUiState
import org.example.project.ui.DetailViewModel

class NavigasiDanDetailViewModelTest {

    @BeforeTest
    fun resetSebelumUji() {
        PenyimpananLaporan.resetUntukUji()
    }

    @AfterTest
    fun resetSesudahUji() {
        PenyimpananLaporan.resetUntukUji()
    }

    @Test
    fun detailViewModelMemuatLaporanBerdasarkanIdDanBereaksiSaatStatusDiubah(): Unit = runBlocking {
        val vm = DetailViewModel(id = 1)
        assertIs<DetailUiState.Memuat>(vm.uiState.value)

        val log = mutableListOf<DetailUiState>()
        val job = launch { vm.uiState.collect { log += it } }
        repeat(20) {
            if (vm.uiState.value is DetailUiState.Ada) return@repeat
            delay(25)
        }

        val awal = assertIs<DetailUiState.Ada>(vm.uiState.value)
        assertEquals(1, awal.laporan.id)
        assertEquals("Proyektor mati", awal.laporan.judul)
        assertEquals(StatusLaporan.Baru, awal.laporan.status)

        PenyimpananLaporan.ubahStatus(1, StatusLaporan.Diproses("Pak Joko"))
        repeat(20) {
            val s = vm.uiState.value as? DetailUiState.Ada
            if (s?.laporan?.status is StatusLaporan.Diproses) return@repeat
            delay(25)
        }
        val diproses = assertIs<DetailUiState.Ada>(vm.uiState.value)
        assertEquals(StatusLaporan.Diproses("Pak Joko"), diproses.laporan.status)

        PenyimpananLaporan.ubahStatus(1, StatusLaporan.Selesai("Lampu diganti"))
        repeat(20) {
            val s = vm.uiState.value as? DetailUiState.Ada
            if (s?.laporan?.status is StatusLaporan.Selesai) return@repeat
            delay(25)
        }
        val selesai = assertIs<DetailUiState.Ada>(vm.uiState.value)
        assertEquals(StatusLaporan.Selesai("Lampu diganti"), selesai.laporan.status)

        job.cancel()
        assertEquals(true, log.first() is DetailUiState.Memuat)
    }

    @Test
    fun detailViewModelMengembalikanTidakDitemukanJikaIdTidakAdaLaluBereaksiSaatDitambah(): Unit = runBlocking {
        val vm = DetailViewModel(id = 999)
        val job = launch { vm.uiState.collect { } }
        repeat(20) {
            if (vm.uiState.value is DetailUiState.TidakDitemukan) return@repeat
            delay(25)
        }
        assertIs<DetailUiState.TidakDitemukan>(vm.uiState.value)
        job.cancel()

        // Laporan baru id = 4 akan memicu DetailViewModel(4) berpindah ke Ada.
        val vmBaru = DetailViewModel(id = 4)
        val jobBaru = launch { vmBaru.uiState.collect { } }
        repeat(20) {
            if (vmBaru.uiState.value is DetailUiState.TidakDitemukan) return@repeat
            delay(25)
        }
        assertIs<DetailUiState.TidakDitemukan>(vmBaru.uiState.value)

        PenyimpananLaporan.tambah("AC panas", "GKU 2 R101")
        repeat(20) {
            if (vmBaru.uiState.value is DetailUiState.Ada) return@repeat
            delay(25)
        }
        val baru = assertIs<DetailUiState.Ada>(vmBaru.uiState.value)
        assertEquals(4, baru.laporan.id)
        assertEquals("AC panas", baru.laporan.judul)
        jobBaru.cancel()
    }
}
