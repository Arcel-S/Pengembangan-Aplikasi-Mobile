package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.example.project.data.PenyimpananLaporan
import org.example.project.ui.FormLaporanScreen
import org.example.project.ui.LayarUtama

/** Entry point UI LaporKampus — Pertemuan 4 Bagian 3 (Form MVVM terhubung ke Daftar). */
@Composable
@Preview
fun App() = MaterialTheme {
    var diForm by rememberSaveable { mutableStateOf(false) }
    val daftar by PenyimpananLaporan.daftar.collectAsState()

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    if (diForm) "Buat Laporan Baru" else "Daftar Laporan (${daftar.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(onClick = { diForm = !diForm }) {
                    Text(if (diForm) "Lihat daftar" else "Lapor")
                }
            }
            if (diForm) {
                FormLaporanScreen(modifier = Modifier.weight(1f))
            } else {
                LayarUtama(daftar)
            }
        }
    }
}
