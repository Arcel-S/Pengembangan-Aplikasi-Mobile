package org.example.project.platform

import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

/** Implementasi iOS untuk [Pemberitahu] memakai UNUserNotificationCenter. */
class PemberitahuIos : Pemberitahu {
    override fun tampilkan(judul: String, isi: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle(judul)
            setBody(isi)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = "lapor_${judul.hashCode()}",
            content = content,
            trigger = null,
        )
        UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(
            request = request,
            withCompletionHandler = null,
        )
    }
}
