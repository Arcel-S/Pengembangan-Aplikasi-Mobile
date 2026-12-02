package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.project.ai.AsistenGagal
import org.example.project.ai.AsistenLaporan
import org.example.project.ai.AsistenPalsu
import org.example.project.ai.SaranLaporan
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan
import org.example.project.sapaan

/** Layar Asisten AI (Modul 9): saran kategori/gedung/urgensi yang bisa diubah atau diabaikan pelapor. */
@Composable
fun LayarAsisten(
    asisten: AsistenLaporan = AsistenPalsu(),
    onPakai: (SaranLaporan, String) -> Unit = { _, _ -> },
    onIsiManual: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var simulasikanGagal by rememberSaveable { mutableStateOf(false) }
    val vm = remember(asisten) {
        AsistenViewModel(
            asisten = object : AsistenLaporan {
                private val gagal = AsistenGagal(jedaMs = 150L)
                override suspend fun sarankan(isi: String): Result<SaranLaporan> =
                    if (simulasikanGagal) gagal.sarankan(isi) else asisten.sarankan(isi)
            }
        )
    }
    val state by vm.ui.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Asisten laporan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Text(
                text = "Privasi AI: jangan kirim NIM, nomor HP, nama orang, atau foto wajah. " +
                    "Hanya teks deskripsi kerusakan yang dikirim ke layanan AI.",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall,
            )
        }
        OutlinedTextField(
            value = deskripsi,
            onValueChange = { deskripsi = it },
            label = { Text("Deskripsi kerusakan fasilitas") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { deskripsi = "AC di GKU 1 R201 netes ke meja, lantai licin" },
                enabled = state != AsistenUiState.Memuat,
            ) {
                Text("Contoh AC GKU 1")
            }
            FilterChip(
                selected = simulasikanGagal,
                onClick = { simulasikanGagal = !simulasikanGagal },
                label = { Text(if (simulasikanGagal) "Simulasi Gagal: ON" else "Simulasi Gagal") },
            )
        }
        Button(
            onClick = { vm.minta(deskripsi) },
            enabled = deskripsi.isNotBlank() && state != AsistenUiState.Memuat,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (state == AsistenUiState.Memuat) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Meminta saran...")
            } else {
                Text("Minta saran AI")
            }
        }

        when (val s = state) {
            AsistenUiState.Kosong -> Text(
                "Tulis deskripsi keluhan lalu tekan Minta saran AI. Saran hanya membantu, keputusan tetap di tangan pelapor.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AsistenUiState.Memuat -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Text("Sedang menganalisis deskripsi...")
            }
            is AsistenUiState.Saran -> KartuSaran(
                saran = s.isi,
                onPakai = {
                    val isiTeks = deskripsi
                    vm.abaikan()
                    onPakai(s.isi, isiTeks)
                },
                onAbaikan = vm::abaikan,
            )
            is AsistenUiState.Gagal -> Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(s.pesan, color = MaterialTheme.colorScheme.error)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = vm::abaikan) { Text("Tutup") }
                        OutlinedButton(onClick = { onIsiManual(deskripsi) }) {
                            Text("Isi form manual")
                        }
                    }
                }
            }
        }
    }
}

/** Layar placeholder tab Profil & ringkasan laporan pelapor (Pertemuan 5 & 6). */
@Composable
fun LayarProfil(
    daftar: List<Laporan> = emptyList(),
    modifier: Modifier = Modifier,
) {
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
