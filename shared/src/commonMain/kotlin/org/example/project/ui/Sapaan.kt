package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import laporkampus.shared.generated.resources.Res
import laporkampus.shared.generated.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource

/** Menampilkan sapaan singkat pelapor di bagian atas layar. */
@Composable
fun SapaanPelapor(nama: String) {
    Text(text = "Halo, $nama", fontSize = 24.sp)
}

/** Menampilkan tombol aksi utama, sekunder, teks, teks elipsis, dan contoh ikon. */
@Composable
fun TombolAksi(
    onKirim: () -> Unit = {},
    onBatal: () -> Unit = {},
    onDetail: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Peringatan laporan aktif",
                tint = Color(0xFFB26A00),
            )
            Icon(
                painter = painterResource(Res.drawable.compose_multiplatform),
                contentDescription = "Logo aplikasi LaporKampus",
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified,
            )
            Text(
                text = "Laporan kerusakan fasilitas kampus perlu segera diverifikasi petugas",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onKirim) { Text("Kirim") }
            OutlinedButton(onClick = onBatal) { Text("Batal") }
            TextButton(onClick = onDetail) { Text("Detail") }
        }
    }
}
