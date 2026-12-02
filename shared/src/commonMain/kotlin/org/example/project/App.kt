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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.example.project.ai.AsistenLaporan
import org.example.project.ai.SaranLaporan
import org.example.project.ai.buatAsisten
import org.example.project.data.BASE_URL
import org.example.project.data.contohTigaLaporan
import org.example.project.data.LaporanApi
import org.example.project.data.SumberLaporanOffline
import org.example.project.data.buatClient
import org.example.project.db.DriverFactory
import org.example.project.db.LaporKampusDb
import org.example.project.nav.RuteAsisten
import org.example.project.nav.RuteBeranda
import org.example.project.nav.RuteDetail
import org.example.project.nav.RuteForm
import org.example.project.nav.RuteProfil
import org.example.project.nav.TAB
import org.example.project.nav.pindahTab
import org.example.project.platform.Pemberitahu
import org.example.project.platform.PenyediaLokasi
import org.example.project.platform.PenyediaLokasiPalsu
import org.example.project.platform.rememberMintaIzinNotifikasi
import org.example.project.ui.DaftarScreen
import org.example.project.ui.DaftarViewModel
import org.example.project.ui.DetailViewModel
import org.example.project.ui.FormLaporanScreen
import org.example.project.ui.FormLaporanViewModel
import org.example.project.ui.LayarAsisten
import org.example.project.ui.LayarDetail
import org.example.project.ui.LayarProfil
import org.example.project.ui.LayarUtama

/** Entry point UI LaporKampus — Pertemuan 9 (Integrasi AI Gemini, Saran Terstruktur, & Form Koreksi). */
@Composable
fun App(
    driverFactory: DriverFactory,
    pemberitahu: Pemberitahu? = null,
    penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(null),
    baseUrl: String = BASE_URL,
    geminiApiKey: String = "",
    asisten: AsistenLaporan = remember(geminiApiKey) { buatAsisten(geminiApiKey) },
) = LaporKampusApp(
    driverFactory = driverFactory,
    pemberitahu = pemberitahu,
    penyediaLokasi = penyediaLokasi,
    baseUrl = baseUrl,
    asisten = asisten,
)

@Composable
fun LaporKampusPreview() = MaterialTheme {
    LayarUtama(semua = contohTigaLaporan, bukaDetail = {}, bukaForm = {})
}

@Composable
fun LaporKampusApp(
    driverFactory: DriverFactory,
    pemberitahu: Pemberitahu? = null,
    penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(null),
    baseUrl: String = BASE_URL,
    asisten: AsistenLaporan = remember { buatAsisten("") },
) = MaterialTheme {
    val db = remember(driverFactory) { LaporKampusDb(driverFactory.createDriver()) }
    val sumberOffline = remember(db, baseUrl) {
        SumberLaporanOffline(db, LaporanApi(buatClient(), baseUrl))
    }
    val nav = rememberNavController()
    var perluSegarkanDaftar by remember { mutableStateOf(0) }
    var sudahMintaIzinNotifikasi by remember { mutableStateOf(false) }
    var saranPendingForm by remember { mutableStateOf<Pair<SaranLaporan?, String>?>(null) }
    val mintaIzinNotifikasi = rememberMintaIzinNotifikasi()
    val daftarTerkini by sumberOffline.pantauSemua().collectAsState(initial = emptyList())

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
                    val vm = viewModel { DaftarViewModel(sumberOffline) }
                    LaunchedEffect(perluSegarkanDaftar) {
                        if (perluSegarkanDaftar > 0) {
                            perluSegarkanDaftar = 0
                            vm.segarkan()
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
                            sumber = sumberOffline,
                            pemberitahu = pemberitahu,
                            onSimpanStatus = { laporanId, statusBaru ->
                                sumberOffline.ubahStatus(laporanId, statusBaru)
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
                    val vm = viewModel { FormLaporanViewModel(sumberOffline, penyediaLokasi) }
                    LaunchedEffect(saranPendingForm) {
                        saranPendingForm?.let { (saran, deskripsi) ->
                            vm.terapkanSaran(saran, deskripsi)
                            saranPendingForm = null
                        }
                    }
                    FormLaporanScreen(
                        selesai = { idBaru ->
                            perluSegarkanDaftar++
                            if (!sudahMintaIzinNotifikasi) {
                                sudahMintaIzinNotifikasi = true
                                mintaIzinNotifikasi()
                            }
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
                    LayarAsisten(
                        asisten = asisten,
                        onPakai = { saran, deskripsi ->
                            saranPendingForm = saran to deskripsi
                            nav.navigate(RuteForm)
                        },
                        onIsiManual = { deskripsi ->
                            saranPendingForm = null to deskripsi
                            nav.navigate(RuteForm)
                        },
                    )
                }
                composable<RuteProfil> {
                    LayarProfil(daftar = daftarTerkini)
                }
            }
        }
    }
}
