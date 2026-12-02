package org.example.project.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import org.example.project.data.SumberUji
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

@OptIn(ExperimentalTestApi::class)
class DaftarLaporanUiTest {

    @Test
    fun layarDaftarMenampilkanLaporanDariFake() = runComposeUiTest {
        val sumber = SumberUji(
            awal = listOf(
                Laporan(1, "AC GKU 1 mati", "GKU 1 R201", null),
                Laporan(2, "Proyektor buram", "Labtek 2", null),
            )
        )
        setContent {
            DaftarScreen(
                bukaDetail = {},
                bukaForm = {},
                vm = DaftarViewModel(sumber),
            )
        }

        waitForIdle()
        onNodeWithText("AC GKU 1 mati").assertIsDisplayed()
        onNodeWithText("Proyektor buram").assertIsDisplayed()
    }

    @Test
    fun tombolFilterAktifMenyembunyikanLaporanSelesai() = runComposeUiTest {
        val sumber = SumberUji(
            awal = listOf(
                Laporan(1, "Kran bocor", "Asrama", null, StatusLaporan.Baru),
                Laporan(2, "Lampu sudah diganti", "GKU 1", null, StatusLaporan.Selesai("Selesai")),
            )
        )
        setContent {
            DaftarScreen(
                bukaDetail = {},
                bukaForm = {},
                vm = DaftarViewModel(sumber),
            )
        }

        waitForIdle()
        onNodeWithText("Lampu sudah diganti").assertIsDisplayed()
        onNodeWithText("Aktif").performClick()
        waitForIdle()
        onNodeWithText("Lampu sudah diganti").assertDoesNotExist()
        onNodeWithText("Kran bocor").assertIsDisplayed()
    }
}
