package org.example.project.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Membuat satu [HttpClient] Ktor untuk seluruh aplikasi dengan JSON parser, timeout terkonfigurasi, dan expectSuccess. */
fun buatClient(
    abaikanKunciAsing: Boolean = true,
    timeoutMs: Long = 10_000,
): HttpClient = HttpClient {
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = abaikanKunciAsing })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = timeoutMs
    }
    expectSuccess = true
}
