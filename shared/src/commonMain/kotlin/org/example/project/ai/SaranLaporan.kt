package org.example.project.ai

import kotlinx.serialization.Serializable

/** Hasil saran AI yang selalu dapat diubah atau diabaikan oleh pelapor sebelum dikirim. */
@Serializable
data class SaranLaporan(
    val kategori: String,
    val gedung: String,
    val urgensi: String,
    val alasan: String = "",
)
