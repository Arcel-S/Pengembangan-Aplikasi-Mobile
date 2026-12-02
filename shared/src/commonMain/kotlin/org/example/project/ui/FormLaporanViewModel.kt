package org.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporanPalsu
import org.example.project.data.pesanUntuk
import org.example.project.model.Laporan

/** ViewModel pengelola state form laporan yang mengirim laporan melalui [Sumber]. */
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanPalsu(jedaSimulasiMs = 0L),
) : ViewModel() {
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

    fun kirim(jedaSimulasiMs: Long = 0L) {
        val s = _uiState.value
        if (!s.bisaKirim) return
        _uiState.value = s.copy(sedangMengirim = true, pesan = null, idTerkirim = null)
        viewModelScope.launch {
            if (jedaSimulasiMs > 0) delay(jedaSimulasiMs)
            _uiState.value = try {
                val tersimpan = sumber.kirim(s.keLaporan())
                FormLaporanUiState(
                    pesan = "Laporan terkirim",
                    idTerkirim = tersimpan.id,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Isi form tetap dipertahankan jika gagal agar pengguna bisa menekan Kirim ulang.
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
