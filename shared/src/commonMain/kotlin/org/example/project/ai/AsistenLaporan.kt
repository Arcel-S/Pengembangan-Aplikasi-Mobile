package org.example.project.ai

import kotlinx.coroutines.delay

/** Kontrak asisten AI untuk menyarankan kategori, gedung, dan urgensi dari deskripsi laporan. */
interface AsistenLaporan {
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

/** Implementasi simulasi tanpa kunci API dan kuota untuk pengembangan UI serta unit test. */
class AsistenPalsu(
    private val jedaMs: Long = 800L,
    private val saran: SaranLaporan = SaranLaporan(
        kategori = "AC",
        gedung = "GKU 1",
        urgensi = "Tinggi",
        alasan = "Saran simulasi (tanpa kunci API): air AC menetes ke meja berpotensi membahayakan.",
    ),
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (jedaMs > 0L) delay(jedaMs)
        return Result.success(saran)
    }
}

/** Implementasi simulasi gagal untuk menguji fallback form manual tanpa crash. */
class AsistenGagal(
    private val jedaMs: Long = 200L,
    private val error: Throwable = IllegalStateException("Layanan AI sedang tidak tersedia."),
) : AsistenLaporan {
    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (jedaMs > 0L) delay(jedaMs)
        return Result.failure(error)
    }
}
