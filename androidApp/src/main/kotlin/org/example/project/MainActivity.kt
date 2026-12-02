package org.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.example.project.db.DriverFactory
import org.example.project.di.LaporKampusConfig
import org.example.project.platform.Pemberitahu
import org.example.project.platform.PemberitahuAndroid
import org.example.project.platform.PenyediaLokasi
import org.example.project.platform.PenyediaLokasiAndroid
import org.example.project.platform.siapkanKanalNotifikasi
import org.koin.dsl.module

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val appContext = applicationContext
        siapkanKanalNotifikasi(appContext)
        val modulAndroid = module {
            single { DriverFactory(appContext) }
            single<Pemberitahu> { PemberitahuAndroid(appContext) }
            single<PenyediaLokasi> { PenyediaLokasiAndroid(appContext) }
            single { LaporKampusConfig(geminiApiKey = BuildConfig.GEMINI_API_KEY) }
        }
        setContent {
            App(modulPlatform = modulAndroid)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    LaporKampusPreview()
}
