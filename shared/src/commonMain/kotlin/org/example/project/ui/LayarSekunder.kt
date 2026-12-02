package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.data.PenyimpananLaporan
import org.example.project.model.StatusLaporan
import org.example.project.sapaan

/** Layar placeholder tab Asisten AI yang akan dihubungkan ke Gemini pada Pertemuan 9. */
@Composable
fun LayarAsisten(modifier: Modifier = Modifier) {
    var drafPertanyaan by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Asisten AI", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Asisten AI, diisi di Modul 9", fontWeight = FontWeight.SemiBold)
                Text(
                    "Rute ini menjadi placeholder tab kedua Bank Proyek dan menyimpan draf input saat berpindah tab.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        OutlinedTextField(
            value = drafPertanyaan,
            onValueChange = { drafPertanyaan = it },
            label = { Text("Catatan pertanyaan fasilitas kampus (draf)") },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Layar placeholder tab Profil & ringkasan laporan pelapor (Pertemuan 5). */
@Composable
fun LayarProfil(modifier: Modifier = Modifier) {
    val daftar by PenyimpananLaporan.daftar.collectAsState()
    val aktif = daftar.count { it.status !is StatusLaporan.Selesai }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Profil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Marcel Kevin Togap Siagian", fontWeight = FontWeight.SemiBold)
                Text("NIM: 123140054 · Teknik Informatika ITERA")
                Text(sapaan(), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ringkasan Laporan", fontWeight = FontWeight.SemiBold)
                Text("Total tersimpan: ${daftar.size} · Masih aktif: $aktif")
            }
        }
    }
}
