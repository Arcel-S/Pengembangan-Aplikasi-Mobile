package org.example.project.ai

import kotlinx.serialization.Serializable

@Serializable
data class Part(val text: String)

@Serializable
data class Content(val parts: List<Part>)

@Serializable
data class Candidate(val content: Content? = null)

@Serializable
data class GeminiResponse(val candidates: List<Candidate>? = null)

@Serializable
data class GenerationConfig(
    val responseMimeType: String,
    val responseSchema: Skema,
)

@Serializable
data class GeminiRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig,
)

fun permintaan(prompt: String) = GeminiRequest(
    contents = listOf(Content(listOf(Part(prompt)))),
    generationConfig = GenerationConfig("application/json", SKEMA_SARAN),
)
