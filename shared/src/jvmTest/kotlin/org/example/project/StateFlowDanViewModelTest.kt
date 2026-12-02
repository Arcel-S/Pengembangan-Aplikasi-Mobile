package org.example.project

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.example.project.data.PenyimpananLaporan
import org.example.project.ui.FormLaporanUiState
import org.example.project.ui.FormLaporanViewModel

class StateFlowDanViewModelTest {

    @BeforeTest
    fun resetSebelumUji() {
        PenyimpananLaporan.resetUntukUji()
    }

    @AfterTest
    fun resetSesudahUji() {
        PenyimpananLaporan.resetUntukUji()
    }

    @Test
    fun eksperimenStateFlowDanGantiUrutanTugasBagian3No3(): Unit = runBlocking {
        // Skenario dasar video: "", "AC", "AC", "AC mati"
        val logDasar = mutableListOf<String>()
        val alurDasar = MutableStateFlow("")
        val jobDasar = launch {
            alurDasar.collect { nilai ->
                logDasar += nilai
                println("[Dasar] terima: '$nilai'")
            }
        }
        delay(20)
        alurDasar.value = "AC"
        delay(20)
        alurDasar.value = "AC" // duplikat berturut-turut: diabaikan
        delay(20)
        alurDasar.value = "AC mati"
        delay(20)
        jobDasar.cancel()
        assertEquals(listOf("", "AC", "AC mati"), logDasar)

        // Skenario ganti urutan (Tugas Bagian 3 #3): "", "AC", "Proyektor", "AC", "AC"
        // Tebakan sebelum jalan: nilai awal "", lalu "AC", "Proyektor", dan "AC" kembali terkirim
        // karena sebelumnya berubah ke "Proyektor"; hanya "AC" terakhir yang ditahan StateFlow.
        val logUrutanBaru = mutableListOf<String>()
        val alurUrutanBaru = MutableStateFlow("")
        val jobBaru = launch {
            alurUrutanBaru.collect { nilai ->
                logUrutanBaru += nilai
                println("[UrutanBaru] terima: '$nilai'")
            }
        }
        delay(20)
        alurUrutanBaru.value = "AC"
        delay(20)
        alurUrutanBaru.value = "Proyektor"
        delay(20)
        alurUrutanBaru.value = "AC"
        delay(20)
        alurUrutanBaru.value = "AC" // sama persis dengan nilai sebelumnya ("AC"): ditahan
        delay(20)
        jobBaru.cancel()
        assertEquals(listOf("", "AC", "Proyektor", "AC"), logUrutanBaru)
    }

    @Test
    fun validasiAturanTigaHurufDanBisaKirimDiUiState() {
        val kosong = FormLaporanUiState()
        assertNull(kosong.galatJudul)
        assertFalse(kosong.bisaKirim)

        val duaHuruf = FormLaporanUiState(judul = "AC", lokasi = "GKU 2")
        assertEquals("Judul minimal 3 huruf", duaHuruf.galatJudul)
        assertFalse(duaHuruf.bisaKirim)

        val valid = FormLaporanUiState(judul = "AC mati", lokasi = "GKU 2")
        assertNull(valid.galatJudul)
        assertTrue(valid.bisaKirim)

        val sedangKirim = valid.copy(sedangMengirim = true)
        assertFalse(sedangKirim.bisaKirim)
    }

    @Test
    fun viewModelMengelolaStateDanMenyimpanKeDaftar(): Unit = runBlocking {
        val vm = FormLaporanViewModel()
        vm.ubahJudul("Judul sangat panjang sekali lebih dari empat puluh karakter ya")
        assertEquals(40, vm.uiState.value.judul.length)

        vm.ubahJudul("Lampu rusak")
        vm.ubahLokasi("Lab Komputer 2")
        assertTrue(vm.uiState.value.bisaKirim)

        val awal = PenyimpananLaporan.daftar.value.size
        vm.kirim(jedaSimulasiMs = 0L)
        delay(50)

        assertEquals(awal + 1, PenyimpananLaporan.daftar.value.size)
        assertEquals("Lampu rusak", PenyimpananLaporan.daftar.value.last().judul)
        assertEquals("", vm.uiState.value.judul)
        assertNotNull(vm.uiState.value.pesan)
    }
}
