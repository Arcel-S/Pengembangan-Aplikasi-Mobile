package org.example.project.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * Kolom teks tanpa state (stateless): nilai [value] turun dari pemanggil,
 * dan perubahan teks dilaporkan ke atas melalui [onValueChange] (Bagian 2 Langkah 5-6).
 */
@Composable
fun KolomTeks(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanGalat: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = pesanGalat != null,
        supportingText = pesanGalat?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Contoh sengaja kesalahan umum Bagian 2 No. 3 ("dua sumber kebenaran"):
 * komponen menyimpan `remember { mutableStateOf(value) }` sendiri sehingga
 * perubahan state dari parent (misalnya tombol Kosongkan) tidak tercermin di kolom.
 */
@Composable
fun KolomTeksDuaSumberSalah(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isi by remember { mutableStateOf(value) }
    OutlinedTextField(
        value = isi,
        onValueChange = {
            isi = it
            onValueChange(it)
        },
        label = { Text(label) },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}
