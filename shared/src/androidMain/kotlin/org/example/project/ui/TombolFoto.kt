package org.example.project.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Komponen Compose Android khusus pengambilan foto bukti beserta penanganan izin CAMERA
 * (Langkah 7 Modul 8): tetap mengizinkan pengiriman tanpa foto saat ditolak, dan menawarkan
 * Buka Pengaturan ketika ditolak permanen.
 */
@Composable
fun TombolFoto(onFoto: (Bitmap?) -> Unit) {
    val context = LocalContext.current
    var ditolak by remember { mutableStateOf(false) }
    var ditolakPermanen by remember { mutableStateOf(false) }

    val kamera = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { onFoto(it) }

    val izin = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { boleh ->
        if (boleh) {
            ditolak = false
            ditolakPermanen = false
            kamera.launch(null)
        } else {
            ditolak = true
            val activity = context.cariActivity()
            val bisaTanyaLagi = activity?.let {
                ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
            } ?: false
            val belumDiizinkan = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) != PackageManager.PERMISSION_GRANTED
            ditolakPermanen = !bisaTanyaLagi && belumDiizinkan
        }
    }

    Column {
        Button(onClick = { izin.launch(Manifest.permission.CAMERA) }) {
            Text("Ambil foto bukti")
        }
        if (ditolak) {
            Text(
                if (ditolakPermanen) {
                    "Izin kamera dimatikan. Tanpa foto, laporan tetap terkirim."
                } else {
                    "Tanpa foto, laporan tetap terkirim."
                },
            )
            if (ditolakPermanen) {
                TextButton(onClick = { bukaPengaturan(context) }) {
                    Text("Buka Pengaturan")
                }
            }
        }
    }
}
