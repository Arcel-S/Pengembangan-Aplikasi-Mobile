package org.example.project.ui

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.project.data.SumberUji

@OptIn(ExperimentalCoroutinesApi::class)
class FormLaporanViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private lateinit var sumber: SumberUji

    @BeforeTest
    fun mulai() {
        Dispatchers.setMain(dispatcher)
        sumber = SumberUji()
    }

    @AfterTest
    fun selesai() {
        Dispatchers.resetMain()
    }

    @Test
    fun kirimBerhasilMengosongkanForm() = runTest(dispatcher) {
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")
        vm.kirim()
        advanceUntilIdle()

        assertEquals(1, sumber.terkirim.size)
        assertEquals("", vm.uiState.value.judul)
    }

    @Test
    fun kirimGagalTidakMenghapusIsian() = runTest(dispatcher) {
        sumber.gagal = true
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("AC mati")
        vm.ubahLokasi("GKU 1 R201")
        vm.kirim()
        advanceUntilIdle()

        assertEquals("AC mati", vm.uiState.value.judul)
        assertNotNull(vm.uiState.value.pesan)
    }

    @Test
    fun judulLebihDariEmpatPuluhKarakterDipotong() {
        val vm = FormLaporanViewModel(sumber)
        vm.ubahJudul("123456789012345678901234567890123456789012345")
        assertEquals(40, vm.uiState.value.judul.length)
    }
}
