package org.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.project.data.PenyimpananLaporan

/** ViewModel pengelola state dan logika pengiriman form laporan (Bagian 3 Langkah 9). */
class FormLaporanViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()

    fun ubahJudul(teks: String) {
        _uiState.update { it.copy(judul = teks.take(40), pesan = null) }
    }

    fun ubahLokasi(teks: String) {
        _uiState.update { it.copy(lokasi = teks, pesan = null) }
    }

    fun ubahDeskripsi(teks: String) {
        _uiState.update { it.copy(deskripsi = teks, pesan = null) }
    }

    fun ubahPrioritas(nilai: Int) {
        _uiState.update { it.copy(prioritas = nilai.coerceIn(1, 5)) }
    }

    fun kosongkan() {
        _uiState.value = FormLaporanUiState()
    }

    fun kirim(jedaSimulasiMs: Long = 800L) {
        if (!_uiState.value.bisaKirim) return
        _uiState.update { it.copy(sedangMengirim = true, pesan = null) }
        viewModelScope.launch {
            if (jedaSimulasiMs > 0) delay(jedaSimulasiMs)
            val state = _uiState.value
            PenyimpananLaporan.tambah(state.judul.trim(), state.lokasi.trim())
            _uiState.update {
                FormLaporanUiState(
                    pesan = "Terkirim! '${state.judul.trim()}' ditambahkan ke daftar.",
                )
            }
        }
    }
}
