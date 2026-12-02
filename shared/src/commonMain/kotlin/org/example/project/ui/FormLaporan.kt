package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Form perbandingan remember vs rememberSaveable untuk uji rotasi (Bagian 1 Langkah 2-4). */
@Composable
fun FormLaporan(modifier: Modifier = Modifier) {
    var judulRemember by remember { mutableStateOf("") }
    var judulSaveable by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Uji Rotasi: remember vs rememberSaveable", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = judulRemember,
            onValueChange = { judulRemember = it.take(40) },
            label = { Text("Judul (remember - hilang saat rotasi)") },
            supportingText = { Text("${judulRemember.length} dari 40") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = judulSaveable,
            onValueChange = { judulSaveable = it.take(40) },
            label = { Text("Judul (rememberSaveable - bertahan saat rotasi)") },
            supportingText = { Text("${judulSaveable.length} dari 40") },
            modifier = Modifier.fillMaxWidth(),
        )
        Text("Nilai remember: $judulRemember")
        Text("Nilai rememberSaveable: $judulSaveable")
    }
}

/** Form eksperimen variabel biasa tanpa Compose State (Bagian 1 No. 1). */
@Composable
fun FormLaporanVariabelBiasa(
    modifier: Modifier = Modifier,
    onLog: (String) -> Unit = { println(it) },
) {
    var judul = ""

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Eksperimen 1: Variabel biasa + println(it)", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = judul,
            onValueChange = {
                judul = it
                onLog(it)
            },
            label = { Text("Judul (var biasa)") },
            supportingText = { Text("${judul.length} dari 40") },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Form eksperimen mutableStateOf tanpa remember (Bagian 1 No. 2). */
@Composable
fun FormLaporanTanpaRemember(
    modifier: Modifier = Modifier,
    onLog: (String) -> Unit = { println("tanpaRemember: $it") },
) {
    var judul by mutableStateOf("")

    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Eksperimen 2: mutableStateOf tanpa remember", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = judul,
            onValueChange = {
                judul = it
                onLog(it)
            },
            label = { Text("Judul (tanpa remember)") },
            supportingText = { Text("${judul.length} dari 40") },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/** Menulis state yang sama dengan 3 gaya deklarasi Compose + mutableStateListOf (Bagian 1 No. 4). */
@Composable
fun DemoTigaGayaState(modifier: Modifier = Modifier) {
    // Gaya 1: MutableState<String> lewat properti .value
    val judulState = remember { mutableStateOf("") }
    // Gaya 2: delegate `by` dengan getValue / setValue
    var judulDelegate by remember { mutableStateOf("") }
    // Gaya 3: destructuring pair (nilai, pengubah)
    val (judulPair, setJudulPair) = remember { mutableStateOf("") }
    val catatanLog = remember { mutableStateListOf<String>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tiga Gaya Penulisan State yang Sama", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = judulState.value,
            onValueChange = { judulState.value = it },
            label = { Text("1. val state = remember { mutableStateOf(\"\") }") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = judulDelegate,
            onValueChange = { judulDelegate = it },
            label = { Text("2. var judul by remember { mutableStateOf(\"\") }") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = judulPair,
            onValueChange = setJudulPair,
            label = { Text("3. val (judul, setJudul) = remember { mutableStateOf(\"\") }") },
            modifier = Modifier.fillMaxWidth(),
        )
        HorizontalDivider()
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    catatanLog.add(
                        "1=${judulState.value} | 2=$judulDelegate | 3=$judulPair",
                    )
                },
            ) {
                Text("Catat ke mutableStateListOf (${catatanLog.size})")
            }
        }
        catatanLog.forEachIndexed { idx, baris ->
            Text("#${idx + 1}: $baris", style = MaterialTheme.typography.bodySmall)
        }
    }
}
