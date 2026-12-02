package org.example.project

import androidx.compose.ui.window.ComposeUIViewController
import org.example.project.ai.AsistenPalsu
import org.example.project.db.DriverFactory
import org.example.project.platform.PemberitahuIos
import org.example.project.platform.PenyediaLokasiIos

fun MainViewController() = ComposeUIViewController {
    App(
        driverFactory = DriverFactory(),
        pemberitahu = PemberitahuIos(),
        penyediaLokasi = PenyediaLokasiIos(),
        asisten = AsistenPalsu(),
    )
}
