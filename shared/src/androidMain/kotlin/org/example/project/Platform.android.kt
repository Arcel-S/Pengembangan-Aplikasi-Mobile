package org.example.project

import android.os.Build

actual fun namaPlatform(): String =
    "Android ${Build.VERSION.SDK_INT}"