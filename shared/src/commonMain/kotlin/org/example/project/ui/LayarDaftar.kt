package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.model.Laporan

/** Menampilkan daftar laporan sederhana memakai Column dengan pengaturan jarak dan perataan. */
@Composable
fun LayarDaftar(
    semua: List<Laporan>,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(12.dp),
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    modifier: Modifier = Modifier.fillMaxWidth().padding(16.dp),
) {
    Column(
        modifier = modifier,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
    ) {
        semua.forEach { laporan ->
            Column {
                Text(laporan.judul, fontWeight = FontWeight.Bold)
                Text(laporan.lokasi, color = Color.Gray)
            }
        }
    }
}
