package org.example.project.ui

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.example.project.ai.AsistenGagal
import org.example.project.ai.AsistenPalsu

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelCommonTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun mulai() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun selesai() {
        Dispatchers.resetMain()
    }

    @Test
    fun awalnyaKosong() {
        val vm = AsistenViewModel(AsistenPalsu())
        assertEquals(AsistenUiState.Kosong, vm.ui.value)
    }

    @Test
    fun asistenBerhasilMenampilkanSaran() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenPalsu())
        vm.minta("AC di GKU 1 R201 netes ke meja")
        advanceUntilIdle()
        assertIs<AsistenUiState.Saran>(vm.ui.value)
    }

    @Test
    fun asistenGagalMenampilkanPesan() = runTest(dispatcher) {
        val vm = AsistenViewModel(AsistenGagal())
        vm.minta("AC di GKU 1 R201 netes ke meja")
        advanceUntilIdle()
        assertIs<AsistenUiState.Gagal>(vm.ui.value)
    }
}
