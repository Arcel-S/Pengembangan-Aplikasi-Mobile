package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.project.db.DriverFactory
import org.example.project.di.LaporKampusConfig
import org.example.project.platform.Pemberitahu
import org.example.project.platform.PemberitahuDesktop
import org.example.project.platform.PenyediaLokasi
import org.example.project.platform.PenyediaLokasiDesktop
import org.koin.dsl.module

fun main() = application {
    val modulDesktop = module {
        single { DriverFactory() }
        single<Pemberitahu> { PemberitahuDesktop() }
        single<PenyediaLokasi> { PenyediaLokasiDesktop() }
        single {
            LaporKampusConfig(
                baseUrl = "http://127.0.0.1:18080",
                geminiApiKey = System.getenv("GEMINI_API_KEY").orEmpty(),
            )
        }
    }
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(modulPlatform = modulDesktop)
    }
}
