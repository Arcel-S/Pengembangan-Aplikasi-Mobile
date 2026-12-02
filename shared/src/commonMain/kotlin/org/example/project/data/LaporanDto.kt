package org.example.project.data

import kotlinx.serialization.Serializable
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** DTO laporan yang diterima dari REST API LaporKampus (Modul 6 Langkah 4). */
@Serializable
data class LaporanDto(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val status: String,
    val petugas: String? = null,
    val catatan: String? = null,
)

/** DTO payload untuk membuat laporan baru melalui POST /laporan (server yang membuat id). */
@Serializable
data class LaporanBaruDto(
    val judul: String,
    val lokasi: String,
)

/** DTO payload untuk memperbarui status laporan melalui PUT /laporan/{id}. */
@Serializable
data class LaporanStatusDto(
    val status: String,
    val petugas: String? = null,
    val catatan: String? = null,
)

/** Menerjemahkan [LaporanDto] dari server menjadi model domain [Laporan] milik aplikasi. */
fun LaporanDto.keLaporan() = Laporan(
    id = id,
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    },
)

/** Menerjemahkan [StatusLaporan] aplikasi ke payload [LaporanStatusDto] untuk server. */
fun StatusLaporan.keStatusDto(): LaporanStatusDto = when (this) {
    StatusLaporan.Baru -> LaporanStatusDto(status = "Baru")
    is StatusLaporan.Diproses -> LaporanStatusDto(status = "Diproses", petugas = petugas)
    is StatusLaporan.Selesai -> LaporanStatusDto(status = "Selesai", catatan = catatan)
}
