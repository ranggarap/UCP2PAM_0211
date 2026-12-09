package com.example.ternakkuucp2.uicontroller.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.repository.ContainerApp
import com.example.ternakkuucp2.repository.RepositoryAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth = ContainerApp.repositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, error = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, error = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun register() {
        val state = _uiState.value
        when {
            state.username.isBlank() ->
                fail(R.string.register_error_username_empty)

            state.username.trim().length < 3 ->
                fail(R.string.register_error_username_short)

            state.username.contains(" ") ->
                fail(R.string.register_error_username_space)

            state.email.isBlank() ->
                fail(R.string.register_error_email_empty)

            !Patterns.EMAIL_ADDRESS.matcher(state.email.trim()).matches() ->
                fail(R.string.register_error_email_invalid)

            state.password.length < 8 ->
                fail(R.string.register_error_password_short)

            state.password != state.confirmPassword ->
                fail(R.string.register_error_password_mismatch)

            else -> {
                _uiState.update { it.copy(isLoading = true, error = null) }
                viewModelScope.launch {
                    repositoryAuth.register(state.username, state.email, state.password)
                        .onSuccess { message ->
                            _uiState.update {
                                it.copy(isLoading = false, successMessage = message)
                            }
                        }
                        .onFailure { throwable ->
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = throwable.message
                                        ?: ContainerApp.string(R.string.register_error_generic)
                                )
                            }
                        }
                }
            }
        }
    }

    private fun fail(messageRes: Int) {
        _uiState.update { it.copy(error = ContainerApp.string(messageRes)) }
    }
}
