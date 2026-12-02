package org.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.example.project.model.Laporan

/** Menumpuk pratinjau foto laporan dengan badge LabelStatus di pojok kanan atas. */
@Composable
fun FotoLaporan(
    laporan: Laporan,
    badgeDiAtas: Boolean = true,
) {
    Box(
        modifier = Modifier.fillMaxWidth().height(160.dp),
        contentAlignment = Alignment.TopEnd,
    ) {
        if (badgeDiAtas) {
            FotoAtauKosong(laporan.fotoUrl)
            Box(Modifier.padding(8.dp)) {
                LabelStatus(laporan.status)
            }
        } else {
            // Eksperimen Tugas Bagian 2 No. 3: LabelStatus di bawah tertimpa FotoAtauKosong (fillMaxSize).
            Box(Modifier.padding(8.dp)) {
                LabelStatus(laporan.status)
            }
            FotoAtauKosong(laporan.fotoUrl)
        }
    }
}

/** Mendemonstrasikan urutan Modifier: padding luar -> background -> padding dalam -> clickable. */
@Composable
fun DemoUrutanModifier(onKlik: () -> Unit = {}) {
    Text(
        text = "Urutan Modifier: margin luar 16dp -> latar -> padding dalam 8dp",
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(Color(0xFFF6EDCF), RoundedCornerShape(8.dp))
            .clickable { onKlik() }
            .padding(8.dp),
    )
}
