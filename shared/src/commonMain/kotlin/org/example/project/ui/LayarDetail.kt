package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.StatusLaporan
import org.example.project.model.label

/** Layar detail laporan dengan tiga keadaan state: Memuat, Ada, dan TidakDitemukan (Bagian 3). */
@Composable
fun LayarDetail(
    state: DetailUiState,
    kembali: () -> Unit,
    onUbahStatus: (StatusLaporan) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = kembali) { Text("< Kembali") }
        when (state) {
            DetailUiState.Memuat -> {
                CircularProgressIndicator()
                Text("Memuat detail laporan...", color = Color.Gray)
            }
            DetailUiState.TidakDitemukan -> {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Laporan tidak ditemukan",
                        modifier = Modifier.padding(16.dp),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
            is DetailUiState.Ada -> {
                val laporan = state.laporan
                Text("Laporan #${laporan.id}", style = MaterialTheme.typography.labelLarge, color = Color.Gray)
                Text(laporan.judul, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(laporan.lokasi, color = Color.Gray)
                LabelStatus(laporan.status)
                Text(laporan.status.label())
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { onUbahStatus(StatusLaporan.Diproses("Pak Joko")) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Proses")
                    }
                    Button(
                        onClick = { onUbahStatus(StatusLaporan.Selesai("Ditangani petugas")) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Selesai")
                    }
                }
            }
        }
    }
}
