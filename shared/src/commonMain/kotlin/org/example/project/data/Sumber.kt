package org.example.project.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Kontrak umum pengambilan, pengiriman, dan pemantauan data entitas bertipe [T] (Modul 6 Langkah 9). */
interface Sumber<T> {
    suspend fun semua(): List<T>
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
    suspend fun kirim(baru: T): T
}

/** Kontrak repository laporan untuk daftar reaktif, penyegaran, dan pembaruan status. */
interface SumberLaporan : Sumber<Laporan> {
    fun pantauSemua(): Flow<List<Laporan>>
    suspend fun segarkan()
    suspend fun ubahStatus(id: Int, statusBaru: StatusLaporan): Laporan
}

/** Membuat satu data contoh laporan untuk simulasi sumber data. */
fun contohLaporan(id: Int) = Laporan(id, "Proyektor mati", "GKU 1 R201", null)

/** Implementasi palsu dari [Sumber] yang mensimulasikan delay, terhubung ke [PenyimpananLaporan]. */
class SumberLaporanPalsu(
    private val jedaSimulasiMs: Long = 500L,
) : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> {
        if (jedaSimulasiMs > 0) delay(jedaSimulasiMs)
        return PenyimpananLaporan.daftar.value
    }

    override suspend fun ambil(id: Int): Laporan {
        delay(1000)
        return PenyimpananLaporan.daftar.value.find { it.id == id } ?: contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val awal = contohLaporan(id)
        emit(awal)
        delay(1500)
        emit(awal.copy(status = StatusLaporan.Diproses("Pak Joko")))
        delay(2000)
        emit(awal.copy(status = StatusLaporan.Selesai("Lampu proyektor diganti")))
    }

    override suspend fun kirim(baru: Laporan): Laporan {
        PenyimpananLaporan.tambah(baru.judul, baru.lokasi)
        return PenyimpananLaporan.daftar.value.last()
    }
}
