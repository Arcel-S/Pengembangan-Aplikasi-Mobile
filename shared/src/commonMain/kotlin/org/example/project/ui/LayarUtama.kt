package org.example.project.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Layar daftar laporan LaporKampus stateless terhadap sumber data: menerima [semua] dari ViewModel. */
@Composable
fun LayarUtama(
    semua: List<Laporan>,
    bukaDetail: (Int) -> Unit,
    bukaForm: () -> Unit,
    onMuatUlang: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var hanyaAktif by rememberSaveable { mutableStateOf(false) }

    val tampil = remember(semua, hanyaAktif) {
        if (hanyaAktif) laporanBelumSelesaiTerbaru(semua)
        else semua.sortedByDescending { it.id }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            FloatingActionButton(onClick = bukaForm) {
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
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "LaporKampus",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${tampil.count { it.status !is StatusLaporan.Selesai }} dari ${semua.size} laporan aktif",
                        color = Color.Gray,
                        fontSize = 13.sp,
                    )
                }
                if (onMuatUlang != null) {
                    OutlinedButton(
                        onClick = onMuatUlang,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("Muat ulang")
                    }
                    Spacer(Modifier.width(6.dp))
                }
                OutlinedButton(
                    onClick = { hanyaAktif = !hanyaAktif },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(if (hanyaAktif) "Semua" else "Aktif")
                }
            }
            DaftarLaporan(
                semua = tampil,
                onPilih = { bukaDetail(it.id) },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}
