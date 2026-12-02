package org.example.project

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.example.project.data.PenyimpananLaporan
import org.example.project.domain.GEDUNG_KAMPUS
import org.example.project.model.StatusLaporan
import org.example.project.platform.PemberitahuPalsu
import org.example.project.platform.PenyediaLokasiPalsu
import org.example.project.ui.DetailViewModel
import org.example.project.ui.FormLaporanViewModel
import org.example.project.ui.keLaporan

class PlatformDanViewModelTest {

    @BeforeTest
    fun resetSebelumUji() {
        PenyimpananLaporan.resetUntukUji()
    }

    @AfterTest
    fun resetSesudahUji() {
        PenyimpananLaporan.resetUntukUji()
    }

    @Test
    fun detailViewModelKabariDanUbahStatusMengirimKePemberitahuPalsu(): Unit = runBlocking {
        val palsu = PemberitahuPalsu()
        val vm = DetailViewModel(id = 1, pemberitahu = palsu)
        vm.kabari("Diproses")
        assertEquals(listOf("Laporan #1: Diproses"), palsu.pesanTerkirim)

        vm.ubahStatus(StatusLaporan.Selesai("Rampung"))
        repeat(20) {
            if (palsu.pesanTerkirim.size >= 2) return@repeat
            delay(25)
        }
        assertEquals(2, palsu.pesanTerkirim.size)
        assertTrue(palsu.pesanTerkirim.last().startsWith("Laporan #1:"))
    }

    @Test
    fun formLaporanMendukungLampiranFotoDanGedungTerdekatTanpaGpsAsli(): Unit = runBlocking {
        val lokasiLabtek = GEDUNG_KAMPUS.getValue("Labtek 1")
        val vm = FormLaporanViewModel(penyediaLokasi = PenyediaLokasiPalsu(lokasiLabtek))

        vm.isiGedungTerdekat()
        repeat(20) {
            if (vm.uiState.value.lokasi.isNotEmpty()) return@repeat
            delay(20)
        }
        assertEquals("Labtek 1", vm.uiState.value.lokasi)

        val contohBytes = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        vm.lampirkanFoto(contohBytes)
        vm.lampirkanFoto(null) // batal tidak menghapus foto yang sudah ada
        assertContentEquals(contohBytes, vm.uiState.value.foto)
        assertEquals("lokal://bukti-4.jpg", vm.uiState.value.keLaporan().fotoUrl)

        vm.hapusFoto()
        assertNull(vm.uiState.value.foto)

        val vmTanpaGps = FormLaporanViewModel(penyediaLokasi = PenyediaLokasiPalsu(null))
        vmTanpaGps.isiGedungTerdekat()
        repeat(20) {
            if (vmTanpaGps.uiState.value.pesan != null) return@repeat
            delay(20)
        }
        assertTrue(vmTanpaGps.uiState.value.pesan?.contains("pilih gedung") == true)
    }
}
