package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.project.data.contohTigaLaporan
import org.example.project.ui.LayarUtama

/** Entry point UI LaporKampus untuk seluruh target platform. */
@Composable
@Preview
fun App() = MaterialTheme {
    LayarUtama(contohTigaLaporan)
}
