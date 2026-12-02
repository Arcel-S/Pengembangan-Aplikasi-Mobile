package org.example.project

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.example.project.domain.gedungTerdekat
import org.example.project.platform.Koordinat
import org.example.project.platform.PemberitahuPalsu

class PlatformDanLokasiTest {

    @Test
    fun gedungTerdekatMemilihGedungDenganJarakKuadratTerkecil() {
        val gedung3 = mapOf(
            "GKU 1" to Koordinat(1.0, 1.0),
            "GKU 2" to Koordinat(1.0, 3.0),
            "Labtek 1" to Koordinat(4.0, 1.0),
        )
        assertEquals("GKU 2", gedungTerdekat(Koordinat(1.2, 2.4), gedung3))

        // Eksperimen Tugas Bagian 2 #1: tambah gedung keempat yang lebih dekat ke (1.2, 2.4).
        val gedung4 = gedung3 + ("Perpustakaan" to Koordinat(1.3, 2.3))
        assertEquals("Perpustakaan", gedungTerdekat(Koordinat(1.2, 2.4), gedung4))
        assertNull(gedungTerdekat(Koordinat(1.2, 2.4), emptyMap()))
    }

    @Test
    fun pemberitahuPalsuMenyimpanSemuaNotifikasiKeMutableList() {
        val palsu = PemberitahuPalsu()
        palsu.tampilkan("Laporan #1", "Diproses: Pak Joko")
        palsu.tampilkan("Laporan #2", "Selesai: Diganti")

        assertEquals(
            listOf(
                "Laporan #1: Diproses: Pak Joko",
                "Laporan #2: Selesai: Diganti",
            ),
            palsu.pesanTerkirim,
        )
    }
}
