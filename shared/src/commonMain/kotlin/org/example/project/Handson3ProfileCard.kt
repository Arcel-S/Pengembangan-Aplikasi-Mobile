package org.example.project

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun Handson3Screen() {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Hands-on 3: Kartu Profil", style = MaterialTheme.typography.titleMedium)
            Text("Nama: Marcel Kevin Togap Siagian")
            Text("NIM: 123140054")
            Row {
                Text("Platform: ")
                Text(namaPlatform())
            }
        }
    }
}
