package org.example.project.data

import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Tiga contoh laporan awal untuk latihan menyusun daftar layar. */
val contohTigaLaporan: List<Laporan> = listOf(
    Laporan(1, "Proyektor mati", "GKU 1 R201", null, StatusLaporan.Baru),
    Laporan(2, "AC mati", "GKU 2 R102", "https://example.com/ac.jpg", StatusLaporan.Diproses("Pak Joko")),
    Laporan(3, "Keran bocor", "Gedung C L1", null, StatusLaporan.Selesai("Diganti")),
)

/** Menghasilkan daftar laporan dummy sebanyak [jumlah] item untuk pengujian performa LazyColumn. */
fun buatLaporanBanyak(jumlah: Int = 200): List<Laporan> = List(jumlah) { idx ->
    val nomor = idx + 1
    val status = when (idx % 3) {
        0 -> StatusLaporan.Baru
        1 -> StatusLaporan.Diproses("Pak Joko")
        else -> StatusLaporan.Selesai("Ditangani petugas")
    }
    Laporan(
        id = nomor,
        judul = "Laporan fasilitas #$nomor",
        lokasi = "Gedung ${(idx % 4) + 1} R${101 + (idx % 10)}",
        fotoUrl = if (idx % 4 == 0) "https://example.com/foto-$nomor.jpg" else null,
        status = status,
    )
}
