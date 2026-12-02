package org.example.project

import kotlin.system.measureTimeMillis
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.example.project.data.ambilLaporan
import org.example.project.data.ambilRiwayat
import org.example.project.data.muatDetail

class CoroutinesBagian2Test {

    @Test
    fun launchMendapatGiliranSaatAwaitDanAsyncBerjalanBersamaan() = runBlocking {
        val urutan = mutableListOf<String>()

        launch {
            urutan.add("Notifikasi terkirim")
        }
        val laporan = async { ambilLaporan(7) }
        val riwayat = async { ambilRiwayat(7) }

        urutan.add(laporan.await().judul)
        urutan.add(riwayat.await().joinToString())

        assertEquals("Notifikasi terkirim", urutan.first())
        assertEquals("Proyektor mati", urutan[1])
        assertEquals("Dikirim 08.10, Diterima 08.40", urutan[2])
    }

    @Test
    fun ukurWaktuBersamaanVsBerurutanDanJebakanSatuBaris() = runBlocking {
        val bersamaan = measureTimeMillis {
            val a = async { ambilLaporan(7) }
            val b = async { ambilRiwayat(7) }
            a.await()
            b.await()
        }
        val berurutan = measureTimeMillis {
            ambilLaporan(7)
            ambilRiwayat(7)
        }
        val satuBaris = measureTimeMillis {
            val a = async { ambilLaporan(7) }.await()
            val b = async { ambilRiwayat(7) }.await()
            assertEquals("Proyektor mati", a.judul)
            assertEquals(2, b.size)
        }

        println("Bersamaan (1000 & 800): $bersamaan ms")
        println("Berurutan (1000 & 800): $berurutan ms")
        println("async{}.await() satu baris: $satuBaris ms")

        assertTrue(bersamaan in 950..1450, "Harapan ~1000 ms, aktual $bersamaan ms")
        assertTrue(berurutan >= 1750, "Harapan ~1800 ms, aktual $berurutan ms")
        assertTrue(satuBaris >= 1750, "Harapan ~1800 ms, aktual $satuBaris ms")
    }

    @Test
    fun tugasBagian2SimulasiDelay1500BersamaanVsBerurutan() = runBlocking {
        suspend fun ambilRiwayat1500(): List<String> {
            delay(1500)
            return listOf("Dikirim 08.10", "Diterima 08.40")
        }

        val bersamaan = measureTimeMillis {
            val a = async { ambilLaporan(7) }
            val b = async { ambilRiwayat1500() }
            a.await()
            b.await()
        }
        val berurutan = measureTimeMillis {
            ambilLaporan(7)
            ambilRiwayat1500()
        }

        println("Bersamaan (1000 & 1500): $bersamaan ms")
        println("Berurutan (1000 & 1500): $berurutan ms")

        assertTrue(bersamaan in 1450..1950, "Harapan ~1500 ms, aktual $bersamaan ms")
        assertTrue(berurutan >= 2450, "Harapan ~2500 ms, aktual $berurutan ms")
    }

    @Test
    fun muatDetailDenganDispatchersIO() = runBlocking {
        val laporan = muatDetail(7)
        assertEquals(7, laporan.id)
        assertEquals("Proyektor mati", laporan.judul)
        assertEquals("GKU 1 R201", laporan.lokasi)
    }
}
