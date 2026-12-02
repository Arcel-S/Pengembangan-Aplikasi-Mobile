package org.example.project.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/**
 * Implementasi tiruan [SumberLaporan] di memori untuk unit test dan UI test:
 * cepat tanpa jaringan/SQLite, bisa diatur gagal via [gagal], dan bisa diperiksa lewat [terkirim].
 */
class SumberUji(awal: List<Laporan> = emptyList()) : SumberLaporan {
    val terkirim = mutableListOf<Laporan>().apply { addAll(awal) }
    var gagal = false
    private val _daftar = MutableStateFlow(terkirim.toList())

    override fun pantauSemua(): Flow<List<Laporan>> = _daftar

    override suspend fun segarkan() {
        if (gagal) error("internet kampus mati")
        _daftar.value = terkirim.toList()
    }

    override suspend fun semua(): List<Laporan> = terkirim.toList()

    override suspend fun ambil(id: Int): Laporan = terkirim.first { it.id == id }

    override fun pantau(id: Int): Flow<Laporan> =
        _daftar.map { daftar -> daftar.first { it.id == id } }

    override suspend fun kirim(baru: Laporan): Laporan {
        if (gagal) error("internet kampus mati")
        val hasil = baru.copy(id = (terkirim.maxOfOrNull { it.id } ?: 0) + 1)
        terkirim += hasil
        _daftar.value = terkirim.toList()
        return hasil
    }

    override suspend fun ubahStatus(id: Int, statusBaru: StatusLaporan): Laporan {
        if (gagal) error("internet kampus mati")
        val idx = terkirim.indexOfFirst { it.id == id }
        val terbarui = terkirim[idx].copy(status = statusBaru)
        terkirim[idx] = terbarui
        _daftar.value = terkirim.toList()
        return terbarui
    }
}
