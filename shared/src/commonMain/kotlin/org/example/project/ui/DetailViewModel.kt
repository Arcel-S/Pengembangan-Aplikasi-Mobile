package org.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.example.project.data.PenyimpananLaporan
import org.example.project.data.Sumber
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan
import org.example.project.model.label
import org.example.project.platform.Pemberitahu

/** Tiga kemungkinan keadaan layar detail laporan (Modul 5 Langkah 7). */
sealed class DetailUiState {
    data object Memuat : DetailUiState()
    data class Ada(val laporan: Laporan) : DetailUiState()
    data object TidakDitemukan : DetailUiState()
}

/**
 * ViewModel layar detail yang mengambil dan memantau satu laporan berdasarkan [id]
 * lewat [Sumber] (atau [PenyimpananLaporan] bila [sumber] tidak diberikan).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModel(
    private val id: Int,
    private val sumber: Sumber<Laporan>? = null,
    private val pemberitahu: Pemberitahu? = null,
    private val onSimpanStatus: (suspend (Int, StatusLaporan) -> Unit)? = null,
) : ViewModel() {
    private val pemicuMuat = MutableStateFlow(0)

    val uiState: StateFlow<DetailUiState> = if (sumber == null) {
        PenyimpananLaporan.daftar
            .map { semua ->
                val laporan = semua.find { it.id == id }
                if (laporan == null) DetailUiState.TidakDitemukan
                else DetailUiState.Ada(laporan)
            }
    } else {
        pemicuMuat.flatMapLatest {
            sumber.pantau(id)
                .map<Laporan, DetailUiState> { DetailUiState.Ada(it) }
                .catch { emit(DetailUiState.TidakDitemukan) }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState.Memuat,
    )

    fun kabari(status: String) {
        pemberitahu?.tampilkan("Laporan #$id", status)
    }

    fun ubahStatus(statusBaru: StatusLaporan) {
        viewModelScope.launch {
            try {
                if (onSimpanStatus != null) {
                    onSimpanStatus.invoke(id, statusBaru)
                } else {
                    PenyimpananLaporan.ubahStatus(id, statusBaru)
                }
                pemicuMuat.value++
                kabari(statusBaru.label())
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Abaikan bila gagal mengubah status; detail saat ini tetap dipertahankan.
            }
        }
    }
}
