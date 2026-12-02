package org.example.project.platform

import androidx.compose.runtime.Composable

/** State aksi pengambil foto bukti agar pesan izin dan tombol Pengaturan tetap di commonMain. */
data class AksiFotoBukti(
    val ambilFoto: () -> Unit,
    val bukaPengaturan: () -> Unit = {},
    val pesanIzin: String? = null,
    val perluBukaPengaturan: Boolean = false,
)

/** Fungsi composable expect untuk mengambil foto bukti dalam bentuk ByteArray JPEG lintas platform. */
@Composable
expect fun rememberAmbilFoto(hasil: (ByteArray?) -> Unit): () -> Unit

/** Pembungkus [rememberAmbilFoto] yang menyertakan status penolakan izin dan aksi Buka Pengaturan. */
@Composable
expect fun rememberAksiFotoBukti(hasil: (ByteArray?) -> Unit): AksiFotoBukti

/** Meminta izin notifikasi runtime jika platform mewajibkannya (Android 13+); no-op di Desktop. */
@Composable
expect fun rememberMintaIzinNotifikasi(): () -> Unit
