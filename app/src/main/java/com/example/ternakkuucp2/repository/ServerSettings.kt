package com.example.ternakkuucp2.repository

/**
 * Alamat backend TernakKU.
 *
 * Default 127.0.0.1 dipakai bersama perintah `adb reverse tcp:3000 tcp:3000`
 * (emulator / HP lewat USB). Jika backend dijalankan di alamat lain, cukup
 * ubah konstanta BASE_URL di bawah.
 */
class ServerSettings {

    val baseUrl: String = BASE_URL

    companion object {
        const val BASE_URL = "http://127.0.0.1:3000/"
    }
}
