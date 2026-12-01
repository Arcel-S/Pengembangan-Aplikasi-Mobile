package org.example.project

expect fun namaPlatform(): String

fun sapaan(): String =
    "LaporKampus berjalan di ${namaPlatform()}"