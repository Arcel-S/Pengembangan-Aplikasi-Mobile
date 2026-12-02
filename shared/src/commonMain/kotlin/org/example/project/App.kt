package org.example.project

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.example.project.data.contohTigaLaporan
import org.example.project.ui.DemoTigaGayaState
import org.example.project.ui.FormLaporan
import org.example.project.ui.FormLaporanRotasi
import org.example.project.ui.FormLaporanSalahDuaSumber
import org.example.project.ui.FormLaporanTanpaRemember
import org.example.project.ui.FormLaporanVariabelBiasa
import org.example.project.ui.LayarUtama

/** Entry point UI LaporKampus — Pertemuan 4 Bagian 2. */
@Composable
@Preview
fun App() = MaterialTheme {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val daftarTab = listOf("Hoisting", "Bug 2 Sumber", "Rotasi P1", "Var Biasa", "Daftar P3")

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                daftarTab.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        label = { Text(label) },
                    )
                }
            }
            when (tab) {
                0 -> FormLaporan(Modifier.weight(1f))
                1 -> FormLaporanSalahDuaSumber(Modifier.weight(1f))
                2 -> FormLaporanRotasi(Modifier.weight(1f))
                3 -> FormLaporanVariabelBiasa(Modifier.weight(1f))
                else -> LayarUtama(contohTigaLaporan)
            }
        }
    }
}
