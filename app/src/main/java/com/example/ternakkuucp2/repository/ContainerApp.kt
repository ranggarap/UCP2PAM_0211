package com.example.ternakkuucp2.repository

import android.content.Context
import androidx.annotation.StringRes
import com.example.ternakkuucp2.apiservice.ApiClient
import com.example.ternakkuucp2.apiservice.ServiceApiTernak

/**
 * Container sederhana (tanpa library DI tambahan) supaya semua ViewModel
 * berbagi instance SessionManager, Retrofit, dan Repository yang sama.
 */
object ContainerApp {

    private var initialized = false

    lateinit var appContext: Context
        private set

    lateinit var sessionManager: SessionManager
        private set

    lateinit var serverSettings: ServerSettings
        private set

    val apiService: ServiceApiTernak by lazy {
        ApiClient.build(sessionManager, serverSettings)
    }

    val repositoryAuth: RepositoryAuth by lazy {
        RepositoryAuth(apiService, sessionManager)
    }

    val repositoryTernak: RepositoryTernak by lazy {
        RepositoryTernak(apiService)
    }

    fun init(context: Context) {
        if (initialized) return
        appContext = context.applicationContext
        sessionManager = SessionManager(appContext)
        serverSettings = ServerSettings()
        initialized = true
    }

    /** Mengambil teks dari strings.xml untuk dipakai di ViewModel / mapper error. */
    fun string(@StringRes resId: Int, vararg args: Any): String =
        appContext.getString(resId, *args)
}
