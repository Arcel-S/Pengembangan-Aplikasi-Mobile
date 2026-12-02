package org.example.project.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

/** Representasi satu item tab pada NavigationBar LaporKampus. */
data class Tab(
    val label: String,
    val ikon: ImageVector,
    val rute: Any,
)

/** Tiga tujuan utama menu bawah sesuai peta navigasi Bank Proyek. */
val TAB = listOf(
    Tab("Beranda", Icons.Default.Home, RuteBeranda),
    Tab("Asisten", Icons.Default.Face, RuteAsisten),
    Tab("Profil", Icons.Default.Person, RuteProfil),
)
