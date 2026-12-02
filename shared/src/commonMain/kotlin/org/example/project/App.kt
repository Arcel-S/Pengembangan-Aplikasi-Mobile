package org.example.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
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
import org.example.project.ui.SapaanPelapor
import org.example.project.ui.TombolAksi

@Composable
@Preview
fun App() = MaterialTheme {
    var statusAksi by remember { mutableStateOf("Belum ada aksi") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeContentPadding()
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SapaanPelapor(nama = "Marcel")
            TombolAksi(
                onKirim = { statusAksi = "Tombol Kirim ditekan" },
                onBatal = { statusAksi = "Tombol Batal ditekan" },
                onDetail = { statusAksi = "Tombol Detail ditekan" },
            )
            Text(statusAksi)
        }
    }
}