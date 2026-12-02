package org.example.project

import androidx.compose.ui.window.ComposeUIViewController
import org.example.project.db.DriverFactory
import org.example.project.di.LaporKampusConfig
import org.example.project.platform.Pemberitahu
import org.example.project.platform.PemberitahuIos
import org.example.project.platform.PenyediaLokasi
import org.example.project.platform.PenyediaLokasiIos
import org.koin.dsl.module

fun MainViewController() = ComposeUIViewController {
    val modulIos = module {
        single { DriverFactory() }
        single<Pemberitahu> { PemberitahuIos() }
        single<PenyediaLokasi> { PenyediaLokasiIos() }
        single { LaporKampusConfig() }
    }
    App(modulPlatform = modulIos)
}
