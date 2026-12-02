package org.example.project.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse

/** Implementasi iOS [PenyediaLokasi] menggunakan CLLocationManager. */
class PenyediaLokasiIos : PenyediaLokasi {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun sekarang(): Koordinat? {
        val status = CLLocationManager.authorizationStatus()
        if (status != kCLAuthorizationStatusAuthorizedWhenInUse &&
            status != kCLAuthorizationStatusAuthorizedAlways
        ) {
            return null
        }
        val location = CLLocationManager().location ?: return null
        return location.coordinate.useContents { Koordinat(lat = latitude, lon = longitude) }
    }
}
