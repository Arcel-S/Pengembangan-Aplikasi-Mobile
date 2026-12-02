package org.example.project.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Mengambil detail satu laporan dari server (simulasi delay 1000 ms). */
suspend fun ambilLaporan(id: Int): Laporan {
    delay(1000) // pura-pura menunggu server
    return Laporan(id, "Proyektor mati", "GKU 1 R201", null)
}

/** Mengambil riwayat singkat laporan (simulasi delay 800 ms). */
suspend fun ambilRiwayat(id: Int): List<String> {
    delay(800)
    return listOf("Dikirim 08.10", "Diterima 08.40")
}

/** Memuat detail laporan pada Dispatchers.IO agar tidak memblokir thread UI. */
suspend fun muatDetail(id: Int): Laporan =
    withContext(Dispatchers.IO) {
        ambilLaporan(id)
    }

/** Memancarkan aliran perubahan status laporan dari Baru hingga Selesai. */
fun pantauStatus(id: Int): Flow<StatusLaporan> = flow {
    emit(StatusLaporan.Baru)
    delay(1500)
    emit(StatusLaporan.Diproses("Pak Joko"))
    delay(2000)
    emit(StatusLaporan.Selesai("Lampu proyektor diganti"))
}
