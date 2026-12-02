package org.example.project.platform

/** Abstraksi pengiriman notifikasi lokal status laporan (Modul 8 Langkah 2 & 10). */
interface Pemberitahu {
    fun tampilkan(judul: String, isi: String)
}

/**
 * Implementasi palsu [Pemberitahu] untuk pengujian unit di commonTest/jvmTest
 * tanpa bergantung pada NotificationManager Android maupun UNUserNotificationCenter iOS.
 */
class PemberitahuPalsu : Pemberitahu {
    val pesanTerkirim: MutableList<String> = mutableListOf()

    override fun tampilkan(judul: String, isi: String) {
        pesanTerkirim += "$judul: $isi"
    }
}
