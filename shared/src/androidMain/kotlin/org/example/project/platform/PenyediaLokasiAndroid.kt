package org.example.project.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat

/** Implementasi Android [PenyediaLokasi] menggunakan LocationManager bawaan (tanpa Google Play Services). */
class PenyediaLokasiAndroid(
    private val context: Context,
) : PenyediaLokasi {
    @SuppressLint("MissingPermission")
    override suspend fun sekarang(): Koordinat? {
        val izinFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val izinCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!izinFine && !izinCoarse) return null

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val lokasi = manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: return null
        return Koordinat(lat = lokasi.latitude, lon = lokasi.longitude)
    }
}
