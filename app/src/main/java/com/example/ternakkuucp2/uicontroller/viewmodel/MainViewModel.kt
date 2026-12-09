package com.example.ternakkuucp2.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakkuucp2.repository.ContainerApp
import com.example.ternakkuucp2.repository.RepositoryAuth
import com.example.ternakkuucp2.uicontroller.route.DestinasiNavigasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = true,
    val startDestination: String = DestinasiNavigasi.SPLASH
)

class MainViewModel(
    private val repositoryAuth: RepositoryAuth = ContainerApp.repositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            val loggedIn = repositoryAuth.isLoggedIn()
            _uiState.value = MainUiState(
                isLoading = false,
                startDestination = if (loggedIn) {
                    DestinasiNavigasi.HOME
                } else {
                    DestinasiNavigasi.LOGIN
                }
            )
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repositoryAuth.logout()
            _uiState.update { it.copy(startDestination = DestinasiNavigasi.LOGIN) }
            onComplete()
        }
    }
}
