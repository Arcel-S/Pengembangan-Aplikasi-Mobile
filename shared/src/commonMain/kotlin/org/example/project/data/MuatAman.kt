package org.example.project.data

import kotlinx.coroutines.CancellationException
import org.example.project.model.Laporan
import org.example.project.model.ringkas

val sumber: Sumber<Laporan> = SumberLaporanPalsu()

/**
 * Memuat ringkasan laporan secara aman; melempar ulang [CancellationException]
 * agar aturan pembatalan structured concurrency tetap terjaga.
 */
suspend fun muatAman(id: Int): String =
    try {
        require(id > 0) { "id harus positif" }
        sumber.ambil(id).ringkas()
    } catch (e: CancellationException) {
        throw e // pembatalan jangan ditelan
    } catch (e: Exception) {
        "Gagal memuat laporan #$id"
    }
