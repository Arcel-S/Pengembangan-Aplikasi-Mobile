package org.example.project.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

// Alamat dasar mock API LaporKampus (tanpa garis miring di akhir; 10.0.2.2 mengarah ke host emulator Android).
const val BASE_URL = "http://10.0.2.2:18080"

/** Klien REST API untuk endpoint /laporan (Modul 6 Langkah 7). */
class LaporanApi(
    private val client: HttpClient,
    private val baseUrl: String = BASE_URL,
) {
    suspend fun semua(): List<LaporanDto> =
        client.get("$baseUrl/laporan").body()

    suspend fun ambil(id: Int): LaporanDto =
        client.get("$baseUrl/laporan/$id").body()

    suspend fun kirim(baru: LaporanBaruDto): LaporanDto =
        client.post("$baseUrl/laporan") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()

    suspend fun ubahStatus(id: Int, payload: LaporanStatusDto): LaporanDto =
        client.put("$baseUrl/laporan/$id") {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }.body()
}
