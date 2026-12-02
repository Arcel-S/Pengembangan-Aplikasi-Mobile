package org.example.project

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.project.nav.RuteAsisten
import org.example.project.nav.RuteBeranda
import org.example.project.nav.RuteDetail
import org.example.project.nav.RuteForm
import org.example.project.nav.RuteProfil
import org.example.project.ui.FormLaporanScreen
import org.example.project.ui.LayarDetail
import org.example.project.ui.LayarUtama

/** Entry point UI LaporKampus — Pertemuan 5 Bagian 1 (NavHost & Rute Bertipe). */
@Composable
@Preview
fun App() = LaporKampusApp()

@Composable
fun LaporKampusApp() = MaterialTheme {
    val nav = rememberNavController()
    Surface(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
        ) {
            composable<RuteBeranda> {
                LayarUtama(
                    bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                    bukaForm = { nav.navigate(RuteForm) },
                )
            }
            composable<RuteDetail> { entry ->
                val rute: RuteDetail = entry.toRoute()
                LayarDetail(id = rute.id, kembali = { nav.popBackStack() })
            }
            composable<RuteForm> {
                FormLaporanScreen(modifier = Modifier.fillMaxSize())
            }
            composable<RuteAsisten> {
                Text("Asisten AI, diisi di Modul 9", modifier = Modifier.padding(16.dp))
            }
            composable<RuteProfil> {
                Text("Profil", modifier = Modifier.padding(16.dp))
            }
        }
    }
}
