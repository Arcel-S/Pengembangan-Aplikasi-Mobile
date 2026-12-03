package org.example.project

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.example.project.ai.AsistenGemini
import org.example.project.ai.SaranLaporan
import org.example.project.data.buatClient

class AsistenGeminiHttpTest {

    @Test
    fun asistenGeminiMemparseDuaTahapDanMenanganiHttpErrorDanFilterKeamanan(): Unit = runBlocking {
        val statusCode = AtomicInteger(200)
        val responseBody = AtomicReference(
            """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      {
                        "text": "{\"kategori\":\"AC\",\"gedung\":\"GKU 1\",\"urgensi\":\"Tinggi\",\"alasan\":\"Air menetes ke meja berisiko konsleting.\"}"
                      }
                    ]
                  }
                }
              ]
            }
            """.trimIndent()
        )
        val recordedQuery = AtomicReference("")
        val recordedBody = AtomicReference("")

        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/models/gemini-3.5-flash-lite:generateContent") { ex ->
            recordedQuery.set(ex.requestURI.rawQuery.orEmpty())
            recordedBody.set(ex.requestBody.readBytes().decodeToString())
            val bytes = responseBody.get().toByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(statusCode.get(), bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        server.start()
        val client = buatClient(timeoutMs = 5_000)
        try {
            val url = "http://127.0.0.1:${server.address.port}/models/gemini-3.5-flash-lite:generateContent"
            val asisten = AsistenGemini(client, kunci = "kunci-uji-lokal", url = url)

            // 1. Sukses parsing GeminiResponse -> SaranLaporan
            val ok = asisten.sarankan("AC di GKU 1 R201 netes ke meja, lantai licin")
            assertTrue(ok.isSuccess)
            assertEquals(
                SaranLaporan(
                    kategori = "AC",
                    gedung = "GKU 1",
                    urgensi = "Tinggi",
                    alasan = "Air menetes ke meja berisiko konsleting.",
                ),
                ok.getOrThrow(),
            )
            assertTrue(recordedQuery.get().contains("key=kunci-uji-lokal"))
            assertTrue(recordedBody.get().contains("\"responseMimeType\":\"application/json\""))
            assertTrue(recordedBody.get().contains("Deskripsi pelapor: AC di GKU 1 R201 netes ke meja, lantai licin"))

            // 2. Candidates kosong (kena filter keamanan) -> Result.failure jelas
            responseBody.set("""{"candidates":[]}""")
            val kosong = asisten.sarankan("uji filter")
            assertTrue(kosong.isFailure)
            assertEquals("Gemini tidak memberi jawaban", kosong.exceptionOrNull()?.message)

            // 3. HTTP 429 kuota habis -> Result.failure (tidak crash)
            statusCode.set(429)
            responseBody.set("""{"error":{"code":429,"message":"Too Many Requests"}}""")
            val rateLimited = asisten.sarankan("uji 429")
            assertTrue(rateLimited.isFailure)

            // 4. Kunci kosong -> Result.failure tanpa panggilan jaringan
            val tanpaKunci = AsistenGemini(client, kunci = "", url = url).sarankan("AC mati")
            assertTrue(tanpaKunci.isFailure)
        } finally {
            client.close()
            server.stop(0)
        }
    }

    @Test
    fun pembatalanCoroutinePadaAsistenGeminiTetapMelemparCancellationException(): Unit = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/slow") { ex ->
            Thread.sleep(600)
            val bytes = """{"candidates":[]}""".toByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        server.start()
        val client = buatClient(timeoutMs = 5_000)
        try {
            val url = "http://127.0.0.1:${server.address.port}/slow"
            val asisten = AsistenGemini(client, kunci = "kunci-uji", url = url)
            val job = async { asisten.sarankan("AC rusak") }
            delay(50)
            job.cancel()
            assertFailsWith<CancellationException> {
                job.await()
            }
        } finally {
            client.close()
            server.stop(0)
        }
    }

    @Test
    fun pesanGagalMeredaksiKunciApiSaatTimeout(): Unit = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/timeout") { ex ->
            Thread.sleep(300)
            val bytes = "{}".toByteArray()
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        server.start()
        val client = buatClient(timeoutMs = 50)
        try {
            val url = "http://127.0.0.1:${server.address.port}/timeout"
            val res = AsistenGemini(client, kunci = "kunci-rahasia-xyz", url = url).sarankan("uji")
            assertTrue(res.isFailure)
            val msg = res.exceptionOrNull()?.message.orEmpty()
            assertTrue(!msg.contains("kunci-rahasia-xyz"), "Kunci tidak boleh bocor di pesan error: $msg")
        } finally {
            client.close()
            server.stop(0)
        }
    }
}
