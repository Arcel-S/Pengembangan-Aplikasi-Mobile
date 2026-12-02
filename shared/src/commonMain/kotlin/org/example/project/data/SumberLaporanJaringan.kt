package org.example.project.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Implementasi repository [Sumber] yang mengambil dan mengirim laporan lewat [LaporanApi] (Modul 6 Langkah 9). */
class SumberLaporanJaringan(private val api: LaporanApi) : Sumber<Laporan> {
    override suspend fun semua(): List<Laporan> =
        api.semua().map { it.keLaporan() }

    override suspend fun ambil(id: Int): Laporan =
        api.ambil(id).keLaporan()

    override fun pantau(id: Int): Flow<Laporan> =
        flow { emit(ambil(id)) }

    override suspend fun kirim(baru: Laporan): Laporan =
        api.kirim(LaporanBaruDto(baru.judul, baru.lokasi)).keLaporan()

    suspend fun ubahStatus(id: Int, statusBaru: StatusLaporan): Laporan =
        api.ubahStatus(id, statusBaru.keStatusDto()).keLaporan()
}
