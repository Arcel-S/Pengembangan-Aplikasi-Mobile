package org.example.project.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.example.project.ai.SaranLaporan
import org.example.project.data.Sumber
import org.example.project.data.SumberLaporanOffline
import org.example.project.data.SumberLaporanPalsu
import org.example.project.data.pesanUntuk
import org.example.project.domain.GEDUNG_KAMPUS
import org.example.project.domain.gedungTerdekat
import org.example.project.model.Laporan
import org.example.project.platform.PenyediaLokasi
import org.example.project.platform.PenyediaLokasiPalsu

/**
 * ViewModel pengelola state form laporan:
 * - Mengirim laporan melalui [Sumber].
 * - Bila [sumber] adalah [SumberLaporanOffline], otomatis memulihkan & menyimpan draf dengan `debounce(500)`.
 * - Mendukung lampiran foto bukti [ByteArray] dan deteksi [gedungTerdekat] melalui [PenyediaLokasi].
 */
@OptIn(FlowPreview::class)
class FormLaporanViewModel(
    private val sumber: Sumber<Laporan> = SumberLaporanPalsu(jedaSimulasiMs = 0L),
    private val penyediaLokasi: PenyediaLokasi = PenyediaLokasiPalsu(null),
) : ViewModel() {
    private val sumberOffline = sumber as? SumberLaporanOffline
    private val _uiState = MutableStateFlow(FormLaporanUiState())
    val uiState: StateFlow<FormLaporanUiState> = _uiState.asStateFlow()
    private var sudahDiubah = false

    init {
        sumberOffline?.ambilDraf()?.let { draf ->
            if (draf.judul.isNotBlank() || draf.lokasi.isNotBlank() || draf.deskripsi.isNotBlank()) {
                _uiState.update {
                    it.copy(
                        judul = draf.judul,
                        lokasi = draf.lokasi,
                        deskripsi = draf.deskripsi,
                    )
                }
            }
        }
        if (sumberOffline != null) {
            viewModelScope.launch {
                _uiState.debounce(500).collect { s ->
                    if (!sudahDiubah || s.pesan == "Laporan terkirim" || s.sedangMengirim) return@collect
                    if (s.judul.isBlank() && s.lokasi.isBlank() && s.deskripsi.isBlank()) {
                        sumberOffline.hapusDraf()
                    } else {
                        sumberOffline.simpanDraf(s.judul, s.lokasi, s.deskripsi)
                    }
                }
            }
        }
    }

    fun ubahJudul(teks: String) {
        sudahDiubah = true
        _uiState.update { it.copy(judul = teks.take(40), pesan = null) }
    }

    fun ubahLokasi(teks: String) {
        sudahDiubah = true
        _uiState.update { it.copy(lokasi = teks, pesan = null) }
    }

    fun ubahKategori(teks: String) {
        sudahDiubah = true
        _uiState.update { it.copy(kategori = teks, pesan = null) }
    }

    fun ubahUrgensi(teks: String) {
        sudahDiubah = true
        _uiState.update { it.copy(urgensi = teks, pesan = null) }
    }

    fun terapkanSaran(saran: SaranLaporan?, deskripsiAwal: String = "") {
        sudahDiubah = true
        _uiState.update { state ->
            state.copy(
                lokasi = saran?.gedung?.takeIf { it.isNotBlank() && it != "Tidak disebut" } ?: state.lokasi,
                kategori = saran?.kategori?.takeIf { it.isNotBlank() } ?: state.kategori,
                urgensi = saran?.urgensi?.takeIf { it.isNotBlank() } ?: state.urgensi,
                deskripsi = deskripsiAwal.ifBlank { state.deskripsi },
                pesan = null,
            )
        }
    }

    fun ubahDeskripsi(teks: String) {
        sudahDiubah = true
        _uiState.update { it.copy(deskripsi = teks, pesan = null) }
    }

    fun ubahPrioritas(nilai: Int) {
        _uiState.update { it.copy(prioritas = nilai.coerceIn(1, 5)) }
    }

    fun lampirkanFoto(data: ByteArray?) {
        if (data != null) {
            _uiState.update { it.copy(foto = data, pesan = null) }
        }
    }

    fun hapusFoto() {
        _uiState.update { it.copy(foto = null) }
    }

    fun isiGedungTerdekat() {
        viewModelScope.launch {
            val koordinat = penyediaLokasi.sekarang()
            val terdekat = koordinat?.let { gedungTerdekat(it, GEDUNG_KAMPUS) }
            if (terdekat != null) {
                sudahDiubah = true
                _uiState.update { it.copy(lokasi = terdekat, pesan = null) }
            } else {
                _uiState.update {
                    it.copy(pesan = "Lokasi belum tersedia atau izin ditolak. Silakan pilih gedung dari daftar.")
                }
            }
        }
    }

    fun kosongkan() {
        sudahDiubah = false
        sumberOffline?.hapusDraf()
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
                sudahDiubah = false
                sumberOffline?.hapusDraf()
                FormLaporanUiState(
                    pesan = "Laporan terkirim",
                    idTerkirim = tersimpan.id,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Isi form dan draf lokal tetap dipertahankan bila gagal agar pengguna bisa mengirim ulang.
                s.copy(sedangMengirim = false, pesan = pesanUntuk(e))
            }
        }
    }
}
