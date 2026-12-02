package org.example.project.domain

import kotlin.math.pow
import org.example.project.platform.Koordinat

/** Daftar koordinat gedung kampus referensi untuk pengisian lokasi otomatis maupun manual. */
val GEDUNG_KAMPUS: Map<String, Koordinat> = mapOf(
    "GKU 1" to Koordinat(-5.3582, 105.3143),
    "GKU 2" to Koordinat(-5.3578, 105.3155),
    "Labtek 1" to Koordinat(-5.3601, 105.3127),
    "Gedung C" to Koordinat(-5.3592, 105.3148),
)

/**
 * Menentukan nama gedung terdekat dari [posisi] dengan jarak kuadrat sederhana
 * (cukup akurat untuk skala area kampus, tanpa ketergantungan GPS di commonMain).
 */
fun gedungTerdekat(
    posisi: Koordinat,
    gedung: Map<String, Koordinat>,
): String? = gedung.minByOrNull { (_, g) ->
    (g.lat - posisi.lat).pow(2) + (g.lon - posisi.lon).pow(2)
}?.key
