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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.project.data.BASE_URL
import org.example.project.data.LaporanApi
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporanJaringan
import org.example.project.data.buatClient
import org.example.project.model.Laporan
import org.example.project.nav.RuteAsisten
import org.example.project.nav.RuteBeranda
import org.example.project.nav.RuteDetail
import org.example.project.nav.RuteForm
import org.example.project.nav.RuteProfil
import org.example.project.nav.TAB
import org.example.project.nav.pindahTab
import org.example.project.ui.DaftarScreen
import org.example.project.ui.DaftarUiState
import org.example.project.ui.DaftarViewModel
import org.example.project.ui.DetailViewModel
import org.example.project.ui.FormLaporanScreen
import org.example.project.ui.FormLaporanViewModel
import org.example.project.ui.LayarAsisten
import org.example.project.ui.LayarDetail
import org.example.project.ui.LayarProfil

/** Entry point UI LaporKampus — Pertemuan 6 (Repository REST API Ktor + Tiga Keadaan Layar). */
@Composable
@Preview
fun App(baseUrl: String = BASE_URL) = LaporKampusApp(baseUrl)

@Composable
fun LaporKampusApp(baseUrl: String = BASE_URL) = MaterialTheme {
    val sumberJaringan = remember(baseUrl) { SumberLaporanJaringan(LaporanApi(buatClient(), baseUrl)) }
    val sumber: Sumber<Laporan> = sumberJaringan
    val nav = rememberNavController()
    var perluSegarkanDaftar by remember { mutableStateOf(0) }
    var daftarTerkini by remember { mutableStateOf<List<Laporan>>(emptyList()) }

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
                    val vm = viewModel { DaftarViewModel(sumber) }
                    val state by vm.uiState.collectAsState()
                    LaunchedEffect(state) {
                        if (state is DaftarUiState.Berhasil) {
                            daftarTerkini = (state as DaftarUiState.Berhasil).laporan
                        } else if (state is DaftarUiState.Kosong) {
                            daftarTerkini = emptyList()
                        }
                    }
                    LaunchedEffect(perluSegarkanDaftar) {
                        if (perluSegarkanDaftar > 0) {
                            perluSegarkanDaftar = 0
                            vm.muat()
                        }
                    }
                    DaftarScreen(
                        vm = vm,
                        bukaDetail = { id -> nav.navigate(RuteDetail(id)) },
                        bukaForm = { nav.navigate(RuteForm) },
                    )
                }
                composable<RuteDetail> { entry ->
                    val id = entry.toRoute<RuteDetail>().id
                    val vm = viewModel(key = "detail_$id") {
                        DetailViewModel(
                            id = id,
                            sumber = sumber,
                            onSimpanStatus = { laporanId, statusBaru ->
                                sumberJaringan.ubahStatus(laporanId, statusBaru)
                                perluSegarkanDaftar++
                            },
                        )
                    }
                    val state by vm.uiState.collectAsState()
                    LayarDetail(
                        state = state,
                        kembali = { nav.popBackStack() },
                        onUbahStatus = vm::ubahStatus,
                    )
                }
                composable<RuteForm> {
                    val vm = viewModel { FormLaporanViewModel(sumber) }
                    FormLaporanScreen(
                        selesai = { idBaru ->
                            perluSegarkanDaftar++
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
                        vm = vm,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                composable<RuteAsisten> {
                    LayarAsisten()
                }
                composable<RuteProfil> {
                    LayarProfil(daftar = daftarTerkini)
                }
            }
        }
    }
}
