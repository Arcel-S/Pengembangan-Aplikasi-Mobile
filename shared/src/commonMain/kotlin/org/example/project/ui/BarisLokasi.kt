package org.example.project.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/** Menampilkan ikon pin, lokasi yang fleksibel, dan waktu laporan dalam satu baris. */
@Composable
fun BarisLokasi(
    lokasi: String,
    waktu: String,
    bobotLokasi: Float = 1f,
    bobotWaktu: Float? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Place, contentDescription = null, tint = Color.Gray)
        Spacer(Modifier.width(4.dp))
        Text(
            text = lokasi,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(bobotLokasi),
        )
        Text(
            text = waktu,
            color = Color.Gray,
            modifier = if (bobotWaktu != null) Modifier.weight(bobotWaktu) else Modifier,
        )
    }
}
