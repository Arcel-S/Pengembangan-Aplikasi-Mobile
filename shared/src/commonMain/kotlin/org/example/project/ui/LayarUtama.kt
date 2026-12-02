package org.example.project.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Layar utama LaporKampus berisi header, filter aktif, daftar laporan lazy, dan FAB tambah. */
@Composable
fun LayarUtama(semua: List<Laporan>) {
    var daftar by remember(semua) { mutableStateOf(semua) }
    var hanyaAktif by remember { mutableStateOf(false) }
    var dipilih by remember { mutableStateOf<Laporan?>(null) }

    val tampil = remember(daftar, hanyaAktif) {
        if (hanyaAktif) laporanBelumSelesaiTerbaru(daftar)
        else daftar.sortedByDescending { it.id }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    val nextId = (daftar.maxOfOrNull { it.id } ?: 0) + 1
                    daftar = daftar + Laporan(
                        id = nextId,
                        judul = "Laporan baru #$nextId",
                        lokasi = "GKU ${(nextId % 3) + 1} R10${nextId % 9}",
                        fotoUrl = null,
                    )
                },
            ) {
                Icon(Icons.Default.Add, contentDescription = "Buat laporan")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("LaporKampus", fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    val ringkasDipilih = dipilih?.let { " | Dipilih: #${it.id} ${it.judul}" } ?: ""
                    Text(
                        text = "${tampil.count { it.status !is StatusLaporan.Selesai }} laporan aktif$ringkasDipilih",
                        color = Color.Gray,
                        fontSize = 13.sp,
                    )
                }
                OutlinedButton(onClick = { hanyaAktif = !hanyaAktif }) {
                    Text(if (hanyaAktif) "Semua" else "Aktif")
                }
            }
            DaftarLaporan(
                semua = tampil,
                onPilih = { dipilih = it },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}
