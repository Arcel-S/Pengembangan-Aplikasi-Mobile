package org.example.project.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private const val KANAL_STATUS = "status"

/** Membuat kanal notifikasi status laporan sekali saat aplikasi Android dimulai. */
fun siapkanKanalNotifikasi(context: Context) {
    val kanal = NotificationChannelCompat.Builder(
        KANAL_STATUS,
        NotificationManagerCompat.IMPORTANCE_DEFAULT,
    ).setName("Status laporan").build()
    NotificationManagerCompat.from(context).createNotificationChannel(kanal)
}

/** Implementasi Android untuk [Pemberitahu] memakai NotificationCompat. */
class PemberitahuAndroid(
    private val context: Context,
) : Pemberitahu {
    @SuppressLint("MissingPermission")
    override fun tampilkan(judul: String, isi: String) {
        val nm = NotificationManagerCompat.from(context)
        if (!nm.areNotificationsEnabled()) return
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        siapkanKanalNotifikasi(context)
        val notif = NotificationCompat.Builder(context, KANAL_STATUS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .setAutoCancel(true)
            .build()
        nm.notify(judul.hashCode(), notif)
    }
}
