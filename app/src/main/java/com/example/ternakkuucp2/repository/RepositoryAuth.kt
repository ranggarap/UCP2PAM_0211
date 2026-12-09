package com.example.ternakkuucp2.repository

import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.apiservice.ApiException
import com.example.ternakkuucp2.apiservice.ServiceApiTernak
import com.example.ternakkuucp2.apiservice.safeApiCall
import com.example.ternakkuucp2.modeldata.LoginRequest
import com.example.ternakkuucp2.modeldata.RegisterRequest
import com.example.ternakkuucp2.modeldata.SessionUser
import kotlinx.coroutines.flow.Flow

class RepositoryAuth(
    private val api: ServiceApiTernak,
    private val sessionManager: SessionManager
) {

    val session: Flow<SessionUser?> = sessionManager.session

    suspend fun login(email: String, password: String): Result<SessionUser> = safeApiCall {
        val response = api.login(LoginRequest(email.trim(), password))
        val token = response.token
            ?: throw ApiException(ContainerApp.string(R.string.repo_login_failed))

        val user = SessionUser(
            id = response.user?.id.orEmpty(),
            username = response.user?.username?.takeIf { it.isNotBlank() }
                ?: email.trim().substringBefore("@"),
            email = email.trim()
        )

        sessionManager.saveSession(token, user)
        user
    }

    suspend fun register(username: String, email: String, password: String): Result<String> =
        safeApiCall {
            val response = api.register(
                RegisterRequest(
                    username = username.trim(),
                    email = email.trim(),
                    password = password
                )
            )
            response.message?.takeIf { it.isNotBlank() }
                ?: ContainerApp.string(R.string.repo_register_success)
        }

    suspend fun logout() = sessionManager.clearSession()

    suspend fun isLoggedIn(): Boolean = !sessionManager.currentToken().isNullOrBlank()
}
