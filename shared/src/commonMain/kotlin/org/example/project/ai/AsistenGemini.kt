package org.example.project.ai

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import org.example.project.data.buatClient

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

/** Model Gemini aktif sesuai ai.google.dev/gemini-api/docs/models (Desember 2026). */
const val GEMINI_MODEL = "gemini-3.5-flash-lite"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

/** Mengembalikan [AsistenGemini] bila kunci API terisi, atau [AsistenPalsu] untuk pengembangan/uji tanpa kuota. */
fun buatAsisten(kunci: String): AsistenLaporan =
    if (kunci.isNotBlank()) AsistenGemini(buatClient(timeoutMs = 30_000), kunci)
    else AsistenPalsu()

/** Implementasi [AsistenLaporan] menggunakan Gemini REST API dengan keluaran JSON terstruktur. */
class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String,
    private val url: String = URL_GEMINI,
) : AsistenLaporan {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (kunci.isBlank()) {
            return Result.failure(IllegalStateException("Kunci API Gemini belum diisi."))
        }
        return try {
            val jawab: GeminiResponse = client.post(url) {
                parameter("key", kunci)
                contentType(ContentType.Application.Json)
                setBody(permintaan(susunPrompt(isi)))
            }.body()
            val teks = jawab.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: error("Gemini tidak memberi jawaban")
            Result.success(json.decodeFromString<SaranLaporan>(teks))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val aman = e.message?.replace(kunci, "[REDACTED]") ?: "Gagal menghubungi Gemini"
            Result.failure(IllegalStateException(aman))
        }
    }
}
