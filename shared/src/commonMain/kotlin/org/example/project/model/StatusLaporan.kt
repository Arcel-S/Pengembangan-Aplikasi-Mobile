package org.example.project.model

/** Status terbatas laporan kerusakan pada LaporKampus. */
sealed class StatusLaporan {
    data object Baru : StatusLaporan()
    data class Diproses(val petugas: String) : StatusLaporan()
    data class Selesai(val catatan: String) : StatusLaporan()
}

/** Mengembalikan nama warna representasi untuk setiap status laporan. */
fun warna(s: StatusLaporan): String = when (s) {
    StatusLaporan.Baru -> "abu-abu"
    is StatusLaporan.Diproses -> "kuning"
    is StatusLaporan.Selesai -> "hijau"
}
