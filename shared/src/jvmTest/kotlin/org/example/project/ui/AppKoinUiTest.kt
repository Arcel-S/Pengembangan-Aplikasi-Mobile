package org.example.project.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertTrue
import org.example.project.ai.AsistenLaporan
import org.example.project.ai.AsistenPalsu
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporan
import org.example.project.data.SumberUji
import org.example.project.di.uiModule
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan
import org.koin.compose.KoinApplication
import org.koin.core.context.stopKoin
import org.koin.dsl.module

@OptIn(ExperimentalTestApi::class)
class AppKoinUiTest {

    @AfterTest
    fun bersihKoin() {
        runCatching { stopKoin() }
    }

    @Test
    fun koinApplicationMenyuntikkanDaftarScreenViaKoinViewModel() = runComposeUiTest {
        val sumber = SumberUji(
            awal = listOf(Laporan(1, "Lampu koridor redup", "GKU 1 Lantai 2", null))
        )
        val modulUjiLayar = module {
            single<SumberLaporan> { sumber }
            single<Sumber<Laporan>> { sumber }
            single<AsistenLaporan> { AsistenPalsu(jedaMs = 0L) }
        }

        setContent {
            KoinApplication(application = { modules(uiModule, modulUjiLayar) }) {
                DaftarScreen(bukaDetail = {}, bukaForm = {})
            }
        }

        waitForIdle()
        onNodeWithText("Lampu koridor redup").assertIsDisplayed()
    }

    @Test
    fun layarDetailMenampilkanLaporanDanTombolStatus() = runComposeUiTest {
        var statusDipilih: StatusLaporan? = null
        setContent {
            LayarDetail(
                state = DetailUiState.Ada(Laporan(7, "AC bocor", "GKU 2 R102", null)),
                kembali = {},
                onUbahStatus = { statusDipilih = it },
            )
        }

        onNodeWithText("Laporan #7").assertIsDisplayed()
        onNodeWithText("AC bocor").assertIsDisplayed()
        onNodeWithText("Proses").performClick()
        assertTrue(statusDipilih is StatusLaporan.Diproses)
    }

    @Test
    fun layarProfilMenampilkanRingkasanLaporan() = runComposeUiTest {
        setContent {
            LayarProfil(
                daftar = listOf(Laporan(1, "AC mati", "GKU 1", null)),
            )
        }

        onNodeWithText("Ringkasan Laporan").assertIsDisplayed()
        onNodeWithText("Total tersimpan: 1 · Masih aktif: 1").assertIsDisplayed()
    }
}
