package org.example.project

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.project.data.PenyimpananLaporan
import org.example.project.nav.RuteAsisten
import org.example.project.nav.RuteBeranda
import org.example.project.nav.RuteDetail
import org.example.project.nav.RuteForm
import org.example.project.nav.RuteProfil
import org.example.project.nav.TAB
import org.example.project.nav.pindahTab
import org.example.project.ui.DetailViewModel
import org.example.project.ui.FormLaporanScreen
import org.example.project.ui.LayarAsisten
import org.example.project.ui.LayarDetail
import org.example.project.ui.LayarProfil
import org.example.project.ui.LayarUtama

/** Entry point UI LaporKampus — Pertemuan 5 Bagian 3 (Navigasi 5 layar + DetailViewModel reaktif). */
@Composable
@Preview
fun App() = LaporKampusApp()

@Composable
fun LaporKampusApp() = MaterialTheme {
    val nav = rememberNavController()
    Surface(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    val entry by nav.currentBackStackEntryAsState()
                    TAB.forEach { tab ->
                        NavigationBarItem(
                            selected = entry?.destination?.hasRoute(tab.rute::class) == true,
                            onClick = { pindahTab(nav, tab.rute) },
                            icon = { Icon(tab.ikon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = RuteBeranda,
                modifier = Modifier.fillMaxSize().padding(padding),
            ) {
                composable<RuteBeranda> {
                    LayarUtama(
                        bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                        bukaForm = { nav.navigate(RuteForm) },
                    )
                }
                composable<RuteDetail> { entry ->
                    val id = entry.toRoute<RuteDetail>().id
                    val vm = viewModel(key = "detail_$id") { DetailViewModel(id) }
                    val state by vm.uiState.collectAsState()
                    LayarDetail(
                        state = state,
                        kembali = { nav.popBackStack() },
                        onUbahStatus = { statusBaru -> PenyimpananLaporan.ubahStatus(id, statusBaru) },
                    )
                }
                composable<RuteForm> {
                    FormLaporanScreen(
                        selesai = {
                            val idBaru = PenyimpananLaporan.daftar.value.lastOrNull()?.id
                            if (idBaru != null) {
                                nav.navigate(RuteDetail(idBaru)) {
                                    popUpTo<RuteBeranda>()
                                    launchSingleTop = true
                                }
                            } else {
                                nav.popBackStack()
                            }
                        },
                        kembali = { nav.popBackStack() },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                composable<RuteAsisten> {
                    LayarAsisten()
                }
                composable<RuteProfil> {
                    LayarProfil()
                }
            }
        }
    }
}
