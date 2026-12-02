package org.example.project.platform

/** Implementasi Desktop JVM [PenyediaLokasi]: tidak ada GPS bawaan, kembalikan null agar pengguna memilih gedung. */
class PenyediaLokasiDesktop : PenyediaLokasi {
    override suspend fun sekarang(): Koordinat? = null
}
