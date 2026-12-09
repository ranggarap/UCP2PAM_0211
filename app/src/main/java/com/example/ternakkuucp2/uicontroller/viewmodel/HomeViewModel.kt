package com.example.ternakkuucp2.uicontroller.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.modeldata.Hewan
import com.example.ternakkuucp2.repository.ContainerApp
import com.example.ternakkuucp2.repository.RepositoryAuth
import com.example.ternakkuucp2.repository.RepositoryTernak
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StatusFilter(@param:StringRes val labelRes: Int) {
    SEMUA(R.string.home_filter_all),
    TERSEDIA(R.string.status_available),
    TERJUAL(R.string.status_sold)
}

data class HomeUiState(
    val hewanList: List<Hewan> = emptyList(),
    val username: String = "",
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val filter: StatusFilter = StatusFilter.SEMUA
) {
    val filteredList: List<Hewan>
        get() = hewanList.filter { hewan ->
            val matchFilter = when (filter) {
                StatusFilter.SEMUA -> true
                StatusFilter.TERSEDIA -> hewan.isTersedia
                StatusFilter.TERJUAL -> !hewan.isTersedia
            }
            val query = searchQuery.trim()
            val matchQuery = query.isBlank() ||
                hewan.nama.contains(query, ignoreCase = true) ||
                hewan.jenis.contains(query, ignoreCase = true)
            matchFilter && matchQuery
        }
}

class HomeViewModel(
    private val repositoryTernak: RepositoryTernak = ContainerApp.repositoryTernak,
    private val repositoryAuth: RepositoryAuth = ContainerApp.repositoryAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadUsername()
    }

    private fun loadUsername() {
        viewModelScope.launch {
            repositoryAuth.session.collect { session ->
                if (session != null) {
                    _uiState.update { it.copy(username = session.username) }
                }
            }
        }
    }

    fun loadHewan(isRefresh: Boolean) {
        if (isRefresh) {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
        } else {
            _uiState.update { it.copy(isLoading = true, error = null) }
        }

        viewModelScope.launch {
            repositoryTernak.getHewan()
                .onSuccess { list ->
                    _uiState.update {
                        it.copy(
                            hewanList = list,
                            isLoading = false,
                            isRefreshing = false,
                            error = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = throwable.message
                                ?: ContainerApp.string(R.string.home_load_error)
                        )
                    }
                }
        }
    }

    fun onSearchQueryChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun onFilterChange(filter: StatusFilter) {
        _uiState.update { it.copy(filter = filter) }
    }
}
