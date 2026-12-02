package org.example.project.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

@Composable
actual fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit = {
    val dialog = FileDialog(null as Frame?, "Pilih foto bukti", FileDialog.LOAD)
    dialog.isVisible = true
    val berkas = dialog.file?.let { File(dialog.directory, it) }
    hasil(berkas?.readBytes())
}

@Composable
actual fun rememberAksiFotoBukti(hasil: (ByteArray?) -> Unit): AksiFotoBukti {
    val ambil = rememberAmbilFoto(hasil)
    return remember(ambil) { AksiFotoBukti(ambilFoto = ambil) }
}

@Composable
actual fun rememberMintaIzinNotifikasi(): () -> Unit = {}
