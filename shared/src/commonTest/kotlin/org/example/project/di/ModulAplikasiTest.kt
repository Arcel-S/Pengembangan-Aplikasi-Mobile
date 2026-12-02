package org.example.project.di

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import org.example.project.ai.AsistenGagal
import org.example.project.ai.AsistenLaporan
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporan
import org.example.project.data.SumberUji
import org.example.project.model.Laporan
import org.example.project.ui.AsistenViewModel
import org.example.project.ui.DaftarViewModel
import org.example.project.ui.DetailViewModel
import org.example.project.ui.FormLaporanViewModel
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module
import org.koin.test.KoinTest
import org.koin.test.get

val modulUji = module {
    single<SumberLaporan> { SumberUji() }
    single<Sumber<Laporan>> { get<SumberLaporan>() }
    single<AsistenLaporan> { AsistenGagal(jedaMs = 0L) }
}

class ModulAplikasiTest : KoinTest {
    @BeforeTest
    fun mulai() {
        startKoin { modules(uiModule, modulUji) }
    }

    @AfterTest
    fun selesai() = stopKoin()

    @Test
    fun formViewModelDirakitKoin() {
        val vm = get<FormLaporanViewModel>()
        assertFalse(vm.uiState.value.bisaKirim)
    }

    @Test
    fun seluruhViewModelDirakitLengkapOlehKoin() {
        assertNotNull(get<DaftarViewModel>())
        assertNotNull(get<AsistenViewModel>())
        assertNotNull(get<DetailViewModel> { parametersOf(1) })
    }
}
