package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.project.db.DriverFactory
import org.example.project.platform.PemberitahuAndroid
import org.example.project.platform.PenyediaLokasiAndroid
import org.example.project.platform.siapkanKanalNotifikasi

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        siapkanKanalNotifikasi(applicationContext)
        val driverFactory = DriverFactory(applicationContext)
        val pemberitahu = PemberitahuAndroid(applicationContext)
        val penyediaLokasi = PenyediaLokasiAndroid(applicationContext)
        setContent {
            App(
                driverFactory = driverFactory,
                pemberitahu = pemberitahu,
                penyediaLokasi = penyediaLokasi,
                geminiApiKey = BuildConfig.GEMINI_API_KEY,
            )
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    LaporKampusPreview()
}
