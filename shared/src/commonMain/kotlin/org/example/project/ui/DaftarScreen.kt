package org.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel

/** Layar daftar offline-first: data dari database, kegagalan jaringan tampil sebagai banner kecil di atas daftar. */
@Composable
fun DaftarScreen(
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    vm: DaftarViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
) {
    val laporan by vm.laporan.collectAsState()
    val pesan by vm.pesan.collectAsState()
    val menyegarkan by vm.menyegarkan.collectAsState()

    Column(modifier = modifier.fillMaxSize()) {
        pesan?.let { teks ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF6EDCF))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = teks,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF4A3D12),
                )
                TextButton(onClick = vm::segarkan) {
                    Text("Coba lagi")
                }
            }
        }

        if (laporan.isEmpty() && menyegarkan) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (laporan.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                PesanKosong(bukaForm, vm::segarkan)
            }
        } else {
            LayarUtama(
                semua = laporan,
                bukaDetail = bukaDetail,
                bukaForm = bukaForm,
                onMuatUlang = vm::segarkan,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun PesanKosong(bukaForm: () -> Unit, onMuatUlang: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Belum ada laporan tersimpan.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onMuatUlang) { Text("Muat ulang") }
            Button(onClick = bukaForm) { Text("Buat laporan") }
        }
    }
}
