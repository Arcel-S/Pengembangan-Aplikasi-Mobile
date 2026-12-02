package org.example.project.platform

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream
import org.example.project.ui.bukaPengaturan
import org.example.project.ui.cariActivity

private fun Bitmap.keJpegBytes(kualitas: Int = 85): ByteArray {
    val keluar = ByteArrayOutputStream()
    compress(Bitmap.CompressFormat.JPEG, kualitas, keluar)
    return keluar.toByteArray()
}

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit {
    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        hasil(bitmap?.keJpegBytes())
    }
    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { boleh ->
        if (boleh) kamera.launch(null) else hasil(null)
    }
    return { izin.launch(Manifest.permission.CAMERA) }
}

@Composable
actual fun rememberAksiFotoBukti(hasil: (ByteArray?) -> Unit): AksiFotoBukti {
    val context = LocalContext.current
    var pesanIzin by remember { mutableStateOf<String?>(null) }
    var perluPengaturan by remember { mutableStateOf(false) }

    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap ->
        pesanIzin = null
        perluPengaturan = false
        hasil(bitmap?.keJpegBytes())
    }
    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { boleh ->
        if (boleh) {
            pesanIzin = null
            perluPengaturan = false
            kamera.launch(null)
        } else {
            val activity = context.cariActivity()
            val bisaTanyaLagi = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false
            val belumDiizinkan = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) != PackageManager.PERMISSION_GRANTED
            perluPengaturan = !bisaTanyaLagi && belumDiizinkan
            pesanIzin = if (perluPengaturan) {
                "Izin kamera dimatikan. Foto membantu petugas melihat kerusakan; tanpa foto, laporan tetap terkirim."
            } else {
                "Izin kamera ditolak. Foto membantu petugas melihat kerusakan, tetapi tanpa foto laporan tetap bisa dikirim."
            }
            hasil(null)
        }
    }

    return AksiFotoBukti(
        ambilFoto = { izin.launch(Manifest.permission.CAMERA) },
        bukaPengaturan = { bukaPengaturan(context) },
        pesanIzin = pesanIzin,
        perluBukaPengaturan = perluPengaturan,
    )
}

@Composable
actual fun rememberMintaIzinNotifikasi(): () -> Unit {
    val context = LocalContext.current
    val peluncur = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { _ -> }
    return {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            peluncur.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
