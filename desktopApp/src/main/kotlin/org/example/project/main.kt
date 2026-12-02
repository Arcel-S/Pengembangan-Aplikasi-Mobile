package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.project.db.DriverFactory
import org.example.project.platform.PemberitahuDesktop
import org.example.project.platform.PenyediaLokasiDesktop

fun main() = application {
    val driverFactory = DriverFactory()
    val pemberitahu = PemberitahuDesktop()
    val penyediaLokasi = PenyediaLokasiDesktop()
    val kunciGemini = System.getenv("GEMINI_API_KEY").orEmpty()
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(
            driverFactory = driverFactory,
            pemberitahu = pemberitahu,
            penyediaLokasi = penyediaLokasi,
            baseUrl = "http://127.0.0.1:18080",
            geminiApiKey = kunciGemini,
        )
    }
}
