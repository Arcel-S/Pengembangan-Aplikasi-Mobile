package org.example.project.ui

import org.example.project.data.buatLaporanBanyak
import org.example.project.data.contohTigaLaporan
import org.example.project.model.StatusLaporan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KoleksiLaporanTest {

    @Test
    fun filterBelumSelesaiDanUrutTerbaru() {
        val hasil = laporanBelumSelesaiTerbaru(contohTigaLaporan)
        assertEquals(listOf(2, 1), hasil.map { it.id })
        assertTrue(hasil.none { it.status is StatusLaporan.Selesai })
    }

    @Test
    fun operasiKoleksiDanDaftar200Item() {
        val banyak = buatLaporanBanyak(200)
        assertEquals(200, banyak.size)

        val perLokasi = contohTigaLaporan.groupBy { it.lokasi }
        assertEquals(3, perLokasi.size)
        assertEquals(1, contohTigaLaporan.count { it.status is StatusLaporan.Baru })
        assertEquals(listOf(3, 2), contohTigaLaporan.sortedByDescending { it.id }.take(2).map { it.id })
    }

    @Test
    fun ulangiMenjalankanLambdaSesuaiJumlah() {
        val log = mutableListOf<Int>()
        ulangi(3) { ke -> log += ke }
        assertEquals(listOf(1, 2, 3), log)
    }
}
