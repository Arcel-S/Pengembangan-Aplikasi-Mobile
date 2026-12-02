package org.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.ai.AsistenGagal
import org.example.project.ai.AsistenLaporan

/**
 * ViewModel layar Asisten AI:
 * hanya mengenal kontrak [AsistenLaporan], mencegah permintaan ganda saat memuat,
 * dan mengubah kegagalan menjadi pesan singkat agar pelapor tetap bisa mengisi form manual.
 */
class AsistenViewModel(private val asisten: AsistenLaporan) : ViewModel() {
    private val _ui = MutableStateFlow<AsistenUiState>(AsistenUiState.Kosong)
    val ui: StateFlow<AsistenUiState> = _ui.asStateFlow()

    fun minta(deskripsi: String, paksaGagal: Boolean = false) {
        if (deskripsi.isBlank() || _ui.value == AsistenUiState.Memuat) return
        viewModelScope.launch {
            _ui.value = AsistenUiState.Memuat
            val hasil = if (paksaGagal) {
                AsistenGagal(jedaMs = 150L).sarankan(deskripsi)
            } else {
                asisten.sarankan(deskripsi)
            }
            _ui.value = hasil.fold(
                onSuccess = { AsistenUiState.Saran(it) },
                onFailure = { AsistenUiState.Gagal("Saran AI belum bisa dibuat. Isi form secara manual.") },
            )
        }
    }

    fun abaikan() {
        _ui.value = AsistenUiState.Kosong
    }
}
