package org.example.project.data

import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException

/** Menerjemahkan kode status HTTP menjadi penjelasan singkat, termasuk cabang pengalihan 3xx (Bagian 1 #4). */
fun artiStatus(kode: Int): String = when (kode / 100) {
    2 -> "berhasil"
    3 -> "pengalihan"
    4 -> "permintaan kita keliru"
    5 -> "server bermasalah"
    else -> "lainnya"
}

/** Menerjemahkan exception jaringan Ktor menjadi pesan ramah pengguna (Modul 6 Langkah 8). */
fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException -> if (e.response.status.value == 404) {
        "Laporan tidak ditemukan."
    } else {
        "Permintaan ditolak server."
    }
    is ServerResponseException -> "Server sedang bermasalah. Coba lagi nanti."
    else -> "Tidak bisa terhubung. Periksa internet."
}
