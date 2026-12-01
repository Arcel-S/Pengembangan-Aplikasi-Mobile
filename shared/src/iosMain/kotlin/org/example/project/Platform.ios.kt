package org.example.project

import platform.UIKit.UIDevice

actual fun namaPlatform(): String =
    UIDevice.currentDevice.systemName()