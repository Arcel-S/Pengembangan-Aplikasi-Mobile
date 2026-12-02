package org.example.project.di

import org.example.project.ai.AsistenLaporan
import org.example.project.ai.buatAsisten
import org.example.project.data.BASE_URL
import org.example.project.data.LaporanApi
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporan
import org.example.project.data.SumberLaporanOffline
import org.example.project.data.buatClient
import org.example.project.db.DriverFactory
import org.example.project.db.LaporKampusDb
import org.example.project.model.Laporan
import org.example.project.platform.PenyediaLokasi
import org.example.project.platform.PenyediaLokasiPalsu
import org.example.project.ui.AsistenViewModel
import org.example.project.ui.DaftarViewModel
import org.example.project.ui.DetailViewModel
import org.example.project.ui.FormLaporanViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Konfigurasi lingkungan yang disuplai oleh titik masuk masing-masing platform. */
data class LaporKampusConfig(
    val baseUrl: String = BASE_URL,
    val geminiApiKey: String = "",
)

/** Modul Koin untuk lapisan data, database SQLDelight, HTTP client, dan asisten AI. */
val dataModule = module {
    single { buatClient() }
    single {
        val config = getOrNull<LaporKampusConfig>() ?: LaporKampusConfig()
        LaporanApi(get(), config.baseUrl)
    }
    single { LaporKampusDb(get<DriverFactory>().createDriver()) }
    single<SumberLaporan> { SumberLaporanOffline(get(), get()) }
    single<Sumber<Laporan>> { get<SumberLaporan>() }
    single<AsistenLaporan> {
        val config = getOrNull<LaporKampusConfig>() ?: LaporKampusConfig()
        buatAsisten(config.geminiApiKey)
    }
}

/** Modul Koin untuk seluruh ViewModel yang mengikuti siklus hidup layar Compose. */
val uiModule = module {
    viewModel { DaftarViewModel(get()) }
    viewModel {
        FormLaporanViewModel(
            sumber = get(),
            penyediaLokasi = getOrNull<PenyediaLokasi>() ?: PenyediaLokasiPalsu(null),
        )
    }
    viewModel { AsistenViewModel(get()) }
    viewModel { (id: Int) ->
        val sumberLaporan = getOrNull<SumberLaporan>()
        DetailViewModel(
            id = id,
            sumber = get(),
            pemberitahu = getOrNull(),
            onSimpanStatus = sumberLaporan?.let { sumber ->
                { laporanId, statusBaru -> sumber.ubahStatus(laporanId, statusBaru) }
            },
        )
    }
}
