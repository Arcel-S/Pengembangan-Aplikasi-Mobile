package org.example.project.ui

import org.example.project.model.Laporan

/** Keadaan eksklusif layar daftar laporan menggunakan sealed interface (Modul 6 Langkah 10 + Tantangan Kosong). */
sealed interface DaftarUiState {
    data object Memuat : DaftarUiState
    data class Berhasil(val laporan: List<Laporan>) : DaftarUiState
    data class Gagal(val pesan: String) : DaftarUiState
    data object Kosong : DaftarUiState
}
