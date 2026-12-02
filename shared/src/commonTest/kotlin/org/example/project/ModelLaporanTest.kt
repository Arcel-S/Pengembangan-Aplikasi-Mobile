package org.example.project.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ModelLaporanTest {

    @Test
    fun dataClassToStringEqualsDanCopy() {
        val a = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val identik = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val b = a.copy(judul = "Proyektor mati total")

        assertEquals(
            "Laporan(id=7, judul=Proyektor mati, lokasi=GKU 1 R201, fotoUrl=null, status=Baru)",
            a.toString()
        )
        assertEquals(a, identik)
        assertEquals("Proyektor mati", a.judul)
        assertEquals("Proyektor mati total", b.judul)
        assertNotEquals(a, b)
    }

    @Test
    fun sealedClassWarnaDanLabel() {
        val baru = StatusLaporan.Baru
        val diproses = StatusLaporan.Diproses("Pak Joko")
        val selesai = StatusLaporan.Selesai("Lampu proyektor diganti")

        assertEquals("abu-abu", warna(baru))
        assertEquals("kuning", warna(diproses))
        assertEquals("hijau", warna(selesai))

        assertEquals("Menunggu petugas", baru.label())
        assertEquals("Ditangani Pak Joko", diproses.label())
        assertEquals("Selesai: Lampu proyektor diganti", selesai.label())
    }

    @Test
    fun nullSafetyDanAdaFotoTanpaTandaSeruGanda() {
        val tanpaFoto = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val fotoKosong = Laporan(8, "AC bocor", "GKU 2 R101", "   ")
        val denganFoto = Laporan(9, "Kursi rusak", "Lab 1", "https://example.com/foto.jpg")

        assertNull(tanpaFoto.fotoUrl?.isNotBlank())
        assertEquals("Belum ada foto", tanpaFoto.fotoUrl ?: "Belum ada foto")

        assertFalse(tanpaFoto.adaFoto())
        assertFalse(fotoKosong.adaFoto())
        assertTrue(denganFoto.adaFoto())
    }

    @Test
    fun extensionRingkasLambdaFilterDanTebakLaluBuktikan() {
        val a = Laporan(7, "Proyektor mati", "GKU 1 R201", null)
        val b = a.copy(id = 8, status = StatusLaporan.Diproses("Pak Joko"))

        val belum = listOf(a, b).filter { it.status is StatusLaporan.Baru }
        assertEquals(listOf("#7 Proyektor mati, GKU 1 R201"), belum.map { it.ringkas() })
        assertEquals("Ditangani Pak Joko", b.status.label())

        // Tebak lalu buktikan (Video 1 menit 06:28–07:15)
        val salinan = a.copy(status = StatusLaporan.Diproses("Pak Joko"))
        assertFalse(a == salinan)
        assertEquals("Menunggu petugas", a.status.label())
        assertEquals("Ditangani Pak Joko", salinan.status.label())
        assertEquals(0, a.fotoUrl?.length ?: 0)
    }
}
