package org.example.project.ui

/** State immutable untuk form pengiriman laporan LaporKampus (Bagian 3 Langkah 8). */
data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val deskripsi: String = "",
    val prioritas: Int = 3,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
) {
    /** Pesan galat muncul ketika judul sudah mulai diketik tetapi kurang dari 3 huruf. */
    val galatJudul: String?
        get() = if (judul.isNotBlank() && judul.trim().length < 3) {
            "Judul minimal 3 huruf"
        } else {
            null
        }

    /** Computed property: tombol kirim aktif hanya jika judul >= 3 huruf, lokasi terisi, dan tidak sedang mengirim. */
    val bisaKirim: Boolean
        get() = judul.trim().length >= 3 &&
            lokasi.isNotBlank() &&
            !sedangMengirim
}
