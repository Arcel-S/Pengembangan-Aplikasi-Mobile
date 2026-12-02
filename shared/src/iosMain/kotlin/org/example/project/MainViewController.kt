package org.example.project

import androidx.compose.ui.window.ComposeUIViewController
import org.example.project.db.DriverFactory

fun MainViewController() = ComposeUIViewController {
    App(driverFactory = DriverFactory())
}
