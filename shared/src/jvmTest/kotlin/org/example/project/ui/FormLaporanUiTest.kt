package org.example.project.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import org.example.project.data.SumberUji

@OptIn(ExperimentalTestApi::class)
class FormLaporanUiTest {

    @Test
    fun kirimAktifSetelahFormDiisi() = runComposeUiTest {
        setContent {
            FormLaporanScreen(vm = FormLaporanViewModel(SumberUji()))
        }

        onNodeWithTag("tombolKirim").assertIsNotEnabled()
        onNodeWithTag("inputJudul").performTextInput("AC")
        onNodeWithText("Judul minimal 3 huruf").assertIsDisplayed()
        onNodeWithTag("inputJudul").performTextInput(" mati")
        onNodeWithTag("inputLokasi").performTextInput("GKU 1 R201")
        onNodeWithTag("tombolKirim").assertIsEnabled()
        onNodeWithTag("tombolKirim").performClick()
        waitForIdle()
        onNodeWithText("Laporan terkirim").assertIsDisplayed()
    }
}
