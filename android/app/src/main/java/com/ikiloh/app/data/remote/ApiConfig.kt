package com.ikiloh.app.data.remote

import android.os.Build

object ApiConfig {

    // ISI DENGAN IP LAPTOP-MU (khusus tes di HP asli). Cara cek: ipconfig -> IPv4 Address
    private const val LAPTOP_IP = "192.168.18.217"

    private fun isEmulator(): Boolean =
        Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.contains("emulator") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for") ||
                Build.PRODUCT.contains("sdk")

    // Otomatis memilih alamat sesuai perangkat
    val BASE_URL: String
        get() = if (isEmulator()) "http://localhost:3000/" else "http://$LAPTOP_IP:3000/"
}