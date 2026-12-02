package org.example.project.model

/** Model data satu laporan kerusakan fasilitas kampus. */
data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val fotoUrl: String?,
    val status: StatusLaporan = StatusLaporan.Baru,
)
