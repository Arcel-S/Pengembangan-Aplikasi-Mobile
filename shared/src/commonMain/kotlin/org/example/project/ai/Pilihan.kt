package org.example.project.ai

import org.example.project.domain.GEDUNG_KAMPUS

/** Daftar pilihan konsisten yang dipakai bersama oleh form laporan, prompt AI, dan JSON responseSchema. */
val KATEGORI = listOf("AC", "Listrik", "Elektronik kelas", "Bangunan", "Air", "Perabot")

val GEDUNG = (GEDUNG_KAMPUS.keys + listOf("Labtek 3", "Perpustakaan", "Tidak disebut")).distinct()

val URGENSI = listOf("Rendah", "Sedang", "Tinggi")
