package com.example.ternakkuucp2.repository

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ternakkuucp2.modeldata.SessionUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "ternakku_session")

/**
 * Menyimpan JWT token dan data pengguna menggunakan DataStore.
 * Token dipakai oleh AuthInterceptor untuk setiap request ke endpoint terproteksi.
 */
class SessionManager(private val context: Context) {

    private val prefs: Flow<Preferences> = context.sessionDataStore.data

    @Volatile
    private var cachedToken: String? = null

    private object Keys {
        val TOKEN = stringPreferencesKey("token")
        val USER_ID = stringPreferencesKey("user_id")
        val USERNAME = stringPreferencesKey("username")
        val EMAIL = stringPreferencesKey("email")
    }

    val session: Flow<SessionUser?> = prefs.map { data ->
        val token = data[Keys.TOKEN]
        if (token.isNullOrBlank()) {
            null
        } else {
            SessionUser(
                id = data[Keys.USER_ID].orEmpty(),
                username = data[Keys.USERNAME].orEmpty(),
                email = data[Keys.EMAIL].orEmpty()
            )
        }
    }

    suspend fun saveSession(token: String, user: SessionUser) {
        cachedToken = token
        context.sessionDataStore.edit { data ->
            data[Keys.TOKEN] = token
            data[Keys.USER_ID] = user.id
            data[Keys.USERNAME] = user.username
            data[Keys.EMAIL] = user.email
        }
    }

    /** Dibaca dari cache lebih dulu supaya interceptor tidak selalu menyentuh disk. */
    suspend fun currentToken(): String? {
        cachedToken?.let { return it }
        val token = prefs.first()[Keys.TOKEN]
        cachedToken = token
        return token
    }

    suspend fun clearSession() {
        cachedToken = null
        context.sessionDataStore.edit { it.clear() }
    }
}
