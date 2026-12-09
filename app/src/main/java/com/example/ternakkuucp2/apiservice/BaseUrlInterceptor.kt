package com.example.ternakkuucp2.apiservice

import com.example.ternakkuucp2.repository.ServerSettings
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Mengganti host/port setiap request sesuai alamat server yang dipilih pengguna,
 * sehingga alamat backend bisa diubah tanpa membangun ulang aplikasi.
 */
class BaseUrlInterceptor(private val serverSettings: ServerSettings) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val baseUrl = serverSettings.baseUrl.toHttpUrlOrNull()
            ?: return chain.proceed(request)

        val newUrl = request.url.newBuilder()
            .scheme(baseUrl.scheme)
            .host(baseUrl.host)
            .port(baseUrl.port)
            .build()

        return chain.proceed(request.newBuilder().url(newUrl).build())
    }
}
