package org.example.project.platform

/** Implementasi Desktop JVM untuk [Pemberitahu]: mencetak kabar status ke log konsol. */
class PemberitahuDesktop : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) {
        println("[Notifikasi] $judul: $isi")
    }
}
