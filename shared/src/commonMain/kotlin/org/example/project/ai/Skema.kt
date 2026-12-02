package org.example.project.ai

import kotlinx.serialization.Serializable

/** Skema JSON terstruktur untuk parameter `responseSchema` pada Gemini API. */
@Serializable
data class Skema(
    val type: String,
    val properties: Map<String, Skema>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null,
)

val SKEMA_SARAN = Skema(
    type = "OBJECT",
    properties = mapOf(
        "kategori" to Skema("STRING", enum = KATEGORI),
        "gedung" to Skema("STRING", enum = GEDUNG),
        "urgensi" to Skema("STRING", enum = URGENSI),
        "alasan" to Skema("STRING"),
    ),
    required = listOf("kategori", "gedung", "urgensi"),
)
