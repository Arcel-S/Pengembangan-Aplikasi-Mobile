package org.example.project.model

/** Label ringkas yang mudah dibaca untuk setiap status laporan. */
fun StatusLaporan.label(): String = when (this) {
    StatusLaporan.Baru -> "Menunggu petugas"
    is StatusLaporan.Diproses -> "Ditangani $petugas"
    is StatusLaporan.Selesai -> "Selesai: $catatan"
}

/** Ringkasan satu baris dari laporan kerusakan. */
fun Laporan.ringkas(): String = "#$id $judul, $lokasi"

/** Memeriksa apakah laporan memiliki URL foto yang tidak kosong tanpa operator !!. */
fun Laporan.adaFoto(): Boolean = fotoUrl?.isNotBlank() ?: false
