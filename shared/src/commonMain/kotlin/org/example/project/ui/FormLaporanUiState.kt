package org.example.project.ui

import org.example.project.model.Laporan

/** State immutable untuk form pengiriman laporan LaporKampus (diperluas Kategori & Urgensi di Modul 9). */
data class FormLaporanUiState(
    val judul: String = "",
    val lokasi: String = "",
    val kategori: String = "",
    val urgensi: String = "",
    val deskripsi: String = "",
    val prioritas: Int = 3,
    val foto: ByteArray? = null,
    val sedangMengirim: Boolean = false,
    val pesan: String? = null,
    val idTerkirim: Int? = null,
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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FormLaporanUiState) return false
        return judul == other.judul &&
            lokasi == other.lokasi &&
            kategori == other.kategori &&
            urgensi == other.urgensi &&
            deskripsi == other.deskripsi &&
            prioritas == other.prioritas &&
            ((foto == null && other.foto == null) || (foto != null && other.foto != null && foto.contentEquals(other.foto))) &&
            sedangMengirim == other.sedangMengirim &&
            pesan == other.pesan &&
            idTerkirim == other.idTerkirim
    }

    override fun hashCode(): Int {
        var result = judul.hashCode()
        result = 31 * result + lokasi.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + urgensi.hashCode()
        result = 31 * result + deskripsi.hashCode()
        result = 31 * result + prioritas
        result = 31 * result + (foto?.contentHashCode() ?: 0)
        result = 31 * result + sedangMengirim.hashCode()
        result = 31 * result + (pesan?.hashCode() ?: 0)
        result = 31 * result + (idTerkirim ?: 0)
        return result
    }
}

/** Mengonversi isi form menjadi objek [Laporan] dengan id 0 (id asli ditetapkan oleh server). */
fun FormLaporanUiState.keLaporan() = Laporan(
    id = 0,
    judul = judul.trim(),
    lokasi = lokasi.trim(),
    fotoUrl = foto?.let { "lokal://bukti-${it.size}.jpg" },
)
