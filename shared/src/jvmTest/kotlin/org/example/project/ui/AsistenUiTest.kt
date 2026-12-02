package org.example.project.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import org.example.project.ai.AsistenGagal
import org.example.project.ai.AsistenPalsu

@OptIn(ExperimentalTestApi::class)
class AsistenUiTest {

    @Test
    fun layarAiMenampilkanSaranDanHilangSaatDiabaikan() = runComposeUiTest {
        setContent {
            LayarAsisten(vm = AsistenViewModel(AsistenPalsu(jedaMs = 0L)))
        }

        onNodeWithTag("inputDeskripsiAi").performTextInput("AC di GKU 1 netes")
        onNodeWithTag("tombolMintaSaran").performClick()

        waitForIdle()
        onNodeWithText("Saran AI").assertIsDisplayed()
        onNodeWithText("Pakai").assertIsDisplayed()

        onNodeWithText("Abaikan").performClick()
        waitForIdle()
        onNodeWithText("Saran AI").assertDoesNotExist()
    }

    @Test
    fun layarAiMenampilkanPesanSaatGagal() = runComposeUiTest {
        setContent {
            LayarAsisten(vm = AsistenViewModel(AsistenGagal(jedaMs = 0L)))
        }

        onNodeWithTag("inputDeskripsiAi").performTextInput("AC di GKU 1 netes")
        onNodeWithTag("tombolMintaSaran").performClick()

        waitForIdle()
        onNodeWithText("Saran AI belum bisa dibuat. Isi form secara manual.").assertIsDisplayed()
    }
}
