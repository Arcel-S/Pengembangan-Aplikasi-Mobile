package org.example.project.nav

import kotlinx.serialization.Serializable

/** Rute bertipe untuk lima layar utama LaporKampus sesuai peta navigasi Bank Proyek. */
@Serializable
data object RuteBeranda

@Serializable
data class RuteDetail(val id: Int)

@Serializable
data object RuteForm

@Serializable
data object RuteAsisten

@Serializable
data object RuteProfil
