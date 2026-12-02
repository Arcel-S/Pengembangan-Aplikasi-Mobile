package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.example.project.data.contohTigaLaporan
import org.example.project.ui.BarisLokasi
import org.example.project.ui.DemoUrutanModifier
import org.example.project.ui.FotoLaporan
import org.example.project.ui.LayarDaftar
import org.example.project.ui.SapaanPelapor

@Composable
@Preview
fun App() = MaterialTheme {
    var pesan by remember { mutableStateOf("Pratinjau Layout Bagian 2") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeContentPadding()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SapaanPelapor(nama = "Marcel")
            FotoLaporan(contohTigaLaporan.first())
            BarisLokasi(
                lokasi = "GKU 1 R201 - Lantai 2 Dekat Pintu Masuk",
                waktu = "08.40",
            )
            BarisLokasi(
                lokasi = "Proporsi 2:1 - Gedung Kuliah Umum 2 Ruang 102",
                waktu = "09.15",
                bobotLokasi = 2f,
                bobotWaktu = 1f,
            )
            DemoUrutanModifier(onKlik = { pesan = "Kartu demo diklik" })
            Text(pesan)
            LayarDaftar(contohTigaLaporan)
        }
    }
}