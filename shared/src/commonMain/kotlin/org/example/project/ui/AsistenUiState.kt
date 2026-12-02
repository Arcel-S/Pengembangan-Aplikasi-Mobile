package org.example.project.ui

import org.example.project.ai.SaranLaporan

/** Empat keadaan layar Asisten AI sesuai Modul 9 Langkah 9. */
sealed interface AsistenUiState {
    data object Kosong : AsistenUiState
    data object Memuat : AsistenUiState
    data class Saran(val isi: SaranLaporan) : AsistenUiState
    data class Gagal(val pesan: String) : AsistenUiState
}
