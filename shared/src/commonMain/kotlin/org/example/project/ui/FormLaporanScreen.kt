package org.example.project.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import kotlin.math.max
import org.example.project.ai.GEDUNG
import org.example.project.ai.KATEGORI
import org.example.project.ai.URGENSI
import org.example.project.platform.rememberAksiFotoBukti
import org.koin.compose.viewmodel.koinViewModel

/** Layar form laporan berbasis MVVM; hanya menutup/berpindah saat [FormLaporanUiState.pesan] == "Laporan terkirim". */
@Composable
fun FormLaporanScreen(
    selesai: (Int?) -> Unit = {},
    kembali: (() -> Unit)? = null,
    vm: FormLaporanViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
) {
    val state by vm.uiState.collectAsState()
    val aksiFoto = rememberAksiFotoBukti { vm.lampirkanFoto(it) }

    LaunchedEffect(state.pesan) {
        if (state.pesan == "Laporan terkirim") selesai(state.idTerkirim)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (kembali != null) {
            TextButton(onClick = kembali, enabled = !state.sedangMengirim) {
                Text("< Kembali")
            }
        }
        Text("Form Laporan (MVVM + ViewModel)", style = MaterialTheme.typography.titleMedium)
        KolomTeks(
            label = "Judul (${state.judul.length} dari 40)",
            value = state.judul,
            onValueChange = vm::ubahJudul,
            pesanGalat = state.galatJudul,
            modifier = Modifier.testTag("inputJudul"),
        )
        KolomTeks(
            label = "Lokasi",
            value = state.lokasi,
            onValueChange = vm::ubahLokasi,
            modifier = Modifier.testTag("inputLokasi"),
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = vm::isiGedungTerdekat,
                enabled = !state.sedangMengirim,
            ) {
                Text("Gedung terdekat")
            }
            GEDUNG.filter { it != "Tidak disebut" }.forEach { namaGedung ->
                FilterChip(
                    selected = state.lokasi == namaGedung,
                    onClick = { vm.ubahLokasi(namaGedung) },
                    label = { Text(namaGedung) },
                )
            }
        }
        Text("Kategori", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KATEGORI.forEach { kategori ->
                FilterChip(
                    selected = state.kategori == kategori,
                    onClick = { vm.ubahKategori(kategori) },
                    label = { Text(kategori) },
                )
            }
        }
        Text("Urgensi", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            URGENSI.forEach { urgensi ->
                FilterChip(
                    selected = state.urgensi == urgensi,
                    onClick = { vm.ubahUrgensi(urgensi) },
                    label = { Text(urgensi) },
                )
            }
        }
        KolomTeks(
            label = "Deskripsi (opsional)",
            value = state.deskripsi,
            onValueChange = vm::ubahDeskripsi,
            singleLine = false,
            minLines = 3,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = aksiFoto.ambilFoto,
                    enabled = !state.sedangMengirim,
                ) {
                    Text("Ambil foto bukti")
                }
                if (state.foto != null) {
                    TextButton(onClick = vm::hapusFoto, enabled = !state.sedangMengirim) {
                        Text("Hapus foto")
                    }
                }
            }
            state.foto?.let { bytes ->
                Text(
                    text = "Foto terlampir, ${max(1, bytes.size / 1024)} KB (${bytes.size} B)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (state.foto == null && aksiFoto.pesanIzin != null) {
                Text(
                    text = aksiFoto.pesanIzin,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
                if (aksiFoto.perluBukaPengaturan) {
                    TextButton(onClick = aksiFoto.bukaPengaturan) {
                        Text("Buka Pengaturan")
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = vm::kosongkan,
                enabled = !state.sedangMengirim,
            ) {
                Text("Kosongkan")
            }
            Button(
                onClick = { vm.kirim() },
                enabled = state.bisaKirim,
                modifier = Modifier.weight(1f).testTag("tombolKirim"),
            ) {
                if (state.sedangMengirim) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Mengirim...")
                } else {
                    Text("Kirim")
                }
            }
        }
        state.pesan?.let { pesan ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = pesan,
                    modifier = Modifier.padding(12.dp),
                    color = if (pesan == "Laporan terkirim") {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                )
            }
        }
    }
}
