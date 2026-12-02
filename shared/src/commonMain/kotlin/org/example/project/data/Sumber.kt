package org.example.project.data

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Kontrak umum pengambilan dan pemantauan data entitas bertipe [T]. */
interface Sumber<T> {
    suspend fun ambil(id: Int): T
    fun pantau(id: Int): Flow<T>
}

/** Membuat satu data contoh laporan untuk simulasi sumber data. */
fun contohLaporan(id: Int) = Laporan(id, "Proyektor mati", "GKU 1 R201", null)

/** Implementasi palsu dari [Sumber] yang mensimulasikan delay dan perubahan status. */
class SumberLaporanPalsu : Sumber<Laporan> {
    override suspend fun ambil(id: Int): Laporan {
        delay(1000)
        return contohLaporan(id)
    }

    override fun pantau(id: Int): Flow<Laporan> = flow {
        val awal = contohLaporan(id)
        emit(awal)
        delay(1500)
        emit(awal.copy(status = StatusLaporan.Diproses("Pak Joko")))
        delay(2000)
        emit(awal.copy(status = StatusLaporan.Selesai("Lampu proyektor diganti")))
    }
}
