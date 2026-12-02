package org.example.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.example.project.db.DriverFactory

fun main() = application {
    val driverFactory = DriverFactory()
    Window(
        onCloseRequest = ::exitApplication,
        title = "LaporKampus",
    ) {
        App(driverFactory = driverFactory, baseUrl = "http://127.0.0.1:18080")
    }
}
