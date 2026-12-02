package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.example.project.ai.AsistenGagal
import org.example.project.ai.AsistenLaporan
import org.example.project.ai.AsistenPalsu
import org.example.project.ai.SaranLaporan
import org.example.project.ui.AsistenUiState
import org.example.project.ui.AsistenViewModel
import org.example.project.ui.FormLaporanViewModel

class AsistenViewModelTest {

    @Test
    fun mintaSaranSuksesLaluAbaikanMengubahStateDenganBenar(): Unit = runBlocking {
        val vm = AsistenViewModel(AsistenPalsu(jedaMs = 0L))
        assertIs<AsistenUiState.Kosong>(vm.ui.value)

        vm.minta("AC di GKU 1 netes")
        var menunggu = 0
        while (vm.ui.value !is AsistenUiState.Saran && menunggu < 50) {
            delay(20)
            menunggu++
        }
        val saranState = assertIs<AsistenUiState.Saran>(vm.ui.value)
        assertEquals("AC", saranState.isi.kategori)
        assertEquals("GKU 1", saranState.isi.gedung)

        vm.abaikan()
        assertIs<AsistenUiState.Kosong>(vm.ui.value)
    }

    @Test
    fun mintaSaatMemuatDiabaikanAgarTidakMemakanKuotaDuaKali(): Unit = runBlocking {
        var jumlahPanggilan = 0
        val vm = AsistenViewModel(
            object : AsistenLaporan {
                override suspend fun sarankan(isi: String): Result<SaranLaporan> {
                    jumlahPanggilan++
                    delay(120)
                    return Result.success(SaranLaporan("Listrik", "GKU 2", "Rendah"))
                }
            }
        )
        vm.minta("Lampu GKU 2 kedip")
        delay(20)
        assertIs<AsistenUiState.Memuat>(vm.ui.value)

        // Panggilan kedua saat Memuat harus diabaikan
        vm.minta("Lampu GKU 2 kedip lagi")
        var menunggu = 0
        while (vm.ui.value !is AsistenUiState.Saran && menunggu < 50) {
            delay(20)
            menunggu++
        }
        assertEquals(1, jumlahPanggilan)
        assertIs<AsistenUiState.Saran>(vm.ui.value)
    }

    @Test
    fun asistenGagalMenghasilkanStateGagalDanFormTetapBisaDikoreksiManual(): Unit = runBlocking {
        val vm = AsistenViewModel(AsistenGagal(jedaMs = 0L))
        vm.minta("AC bocor")
        var menunggu = 0
        while (vm.ui.value !is AsistenUiState.Gagal && menunggu < 50) {
            delay(20)
            menunggu++
        }
        val gagal = assertIs<AsistenUiState.Gagal>(vm.ui.value)
        assertTrue(gagal.pesan.contains("manual", ignoreCase = true))

        val formVm = FormLaporanViewModel()
        formVm.terapkanSaran(
            saran = SaranLaporan("AC", "GKU 1", "Tinggi", "lantai licin"),
            deskripsiAwal = "AC di GKU 1 R201 netes ke meja, lantai licin",
        )
        assertEquals("GKU 1", formVm.uiState.value.lokasi)
        assertEquals("AC", formVm.uiState.value.kategori)
        assertEquals("Tinggi", formVm.uiState.value.urgensi)

        // Pelapor tetap berkuasa mengubah saran AI sebelum mengirim sendiri
        formVm.ubahUrgensi("Sedang")
        formVm.ubahJudul("AC GKU 1 netes")
        assertEquals("Sedang", formVm.uiState.value.urgensi)
        assertTrue(formVm.uiState.value.bisaKirim)
    }
}
