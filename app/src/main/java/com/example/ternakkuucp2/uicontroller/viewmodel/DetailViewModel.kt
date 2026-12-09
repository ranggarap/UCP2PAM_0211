package com.example.ternakkuucp2.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.modeldata.Hewan
import com.example.ternakkuucp2.repository.ContainerApp
import com.example.ternakkuucp2.repository.RepositoryTernak
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val snackbarMessage: String? = null,
    val isDeleted: Boolean = false
)

class DetailViewModel(
    private val repositoryTernak: RepositoryTernak = ContainerApp.repositoryTernak
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState = _uiState.asStateFlow()

    private var loadedId: Int? = null

    fun load(id: Int) {
        loadedId = id
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            repositoryTernak.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update { it.copy(hewan = hewan, isLoading = false) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message
                                ?: ContainerApp.string(R.string.detail_error_not_found)
                        )
                    }
                }
        }
    }

    fun refresh() {
        loadedId?.let { id -> load(id) }
    }

    fun delete() {
        val hewan = _uiState.value.hewan ?: return
        viewModelScope.launch {
            repositoryTernak.deleteHewan(hewan.id)
                .onSuccess { message ->
                    _uiState.update {
                        it.copy(snackbarMessage = message, isDeleted = true)
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            snackbarMessage = throwable.message
                                ?: ContainerApp.string(R.string.detail_delete_error)
                        )
                    }
                }
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
