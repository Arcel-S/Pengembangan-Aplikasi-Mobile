package org.example.project

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

fun getGreetingMessage(): String {
    val platform = namaPlatform()
    return "Halo dari $platform!"
}

@Composable
fun Handson1Screen() {
    var tampil by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Hands-on 1: Expect/Actual", style = MaterialTheme.typography.titleMedium)
        Text(Greeting().greet(), textAlign = TextAlign.Center)
        Button(onClick = { tampil = !tampil }) {
            Text("Cek platform")
        }
        AnimatedVisibility(tampil) {
            Text(getGreetingMessage())
        }
    }
}
