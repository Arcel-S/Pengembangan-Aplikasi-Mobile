package org.example.project.platform

/** Titik koordinat lintang dan bujur (Modul 8 Langkah 9). */
data class Koordinat(val lat: Double, val lon: Double)

/** Abstraksi pengambilan lokasi perangkat; null bila izin ditolak atau lokasi belum tersedia. */
interface PenyediaLokasi {
    suspend fun sekarang(): Koordinat?
}

/** Implementasi palsu [PenyediaLokasi] dengan koordinat tetap untuk pengujian tanpa GPS. */
class PenyediaLokasiPalsu(
    private val lokasiTetap: Koordinat? = Koordinat(-5.3579, 105.3154),
) : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = lokasiTetap
}
