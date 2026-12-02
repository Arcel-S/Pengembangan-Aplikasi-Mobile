package org.example.project.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Penyimpanan bersama sementara untuk daftar laporan memakai StateFlow (Bagian 3). */
object PenyimpananLaporan {
    private val _daftar = MutableStateFlow(contohTigaLaporan)
    val daftar: StateFlow<List<Laporan>> = _daftar.asStateFlow()

    fun tambah(judul: String, lokasi: String): Laporan {
        var tersimpan: Laporan? = null
        _daftar.update { lama ->
            val nextId = (lama.maxOfOrNull { it.id } ?: 0) + 1
            Laporan(nextId, judul, lokasi, null).also { tersimpan = it }.let { lama + it }
        }
        return tersimpan ?: _daftar.value.last()
    }

    fun ubahStatus(id: Int, statusBaru: StatusLaporan) = _daftar.update { lama ->
        lama.map { item -> if (item.id == id) item.copy(status = statusBaru) else item }
    }

    fun resetUntukUji() {
        _daftar.value = contohTigaLaporan
    }
}
