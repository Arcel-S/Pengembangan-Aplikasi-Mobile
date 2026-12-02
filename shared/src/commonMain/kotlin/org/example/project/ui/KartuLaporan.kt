package org.example.project.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Laporan

/** Menampilkan satu laporan dalam Card, mendukung mode ringkas, catatan opsional, dan aksi klik. */
@Composable
fun KartuLaporan(
    laporan: Laporan,
    ringkas: Boolean = false,
    catatan: String? = null,
    onKlik: () -> Unit = {},
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onKlik() },
        elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(laporan.judul, fontWeight = FontWeight.Bold)
                if (!ringkas) {
                    Text(laporan.lokasi, color = Color.Gray)
                    if (catatan != null) {
                        Text(catatan, color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
            LabelStatus(laporan.status)
        }
    }
}

/** Contoh pemakaian KartuLaporan dalam tiga cara: default, ringkas, dan trailing lambda onKlik. */
@Composable
fun ContohTigaCaraKartuLaporan(
    laporan: Laporan,
    onKlikKetiga: () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        KartuLaporan(laporan)
        KartuLaporan(laporan, ringkas = true)
        KartuLaporan(laporan) { onKlikKetiga() }
    }
}
