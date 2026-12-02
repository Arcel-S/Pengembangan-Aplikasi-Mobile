package org.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.project.data.SumberLaporanOffline
import org.example.project.model.Laporan

/**
 * ViewModel daftar laporan offline-first (Modul 7 Langkah 9):
 * - [laporan] selalu berasal dari Flow database lokal.
 * - [pesan] bernilai non-null hanya sebagai banner kecil saat penyegaran jaringan gagal.
 */
class DaftarViewModel(private val sumber: SumberLaporanOffline) : ViewModel() {
    val laporan: StateFlow<List<Laporan>> = sumber.pantauSemua()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _menyegarkan = MutableStateFlow(false)
    val menyegarkan: StateFlow<Boolean> = _menyegarkan.asStateFlow()

    init {
        segarkan()
    }

    fun segarkan() {
        viewModelScope.launch {
            _menyegarkan.value = true
            _pesan.value = try {
                sumber.segarkan()
                null
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Offline. Menampilkan data terakhir."
            } finally {
                _menyegarkan.value = false
            }
        }
    }
}
