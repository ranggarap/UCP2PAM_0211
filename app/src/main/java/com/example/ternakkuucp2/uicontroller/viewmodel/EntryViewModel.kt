package com.example.ternakkuucp2.uicontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.modeldata.FormatData
import com.example.ternakkuucp2.modeldata.StatusHewan
import com.example.ternakkuucp2.repository.ContainerApp
import com.example.ternakkuucp2.repository.RepositoryTernak
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EntryUiState(
    val isEditMode: Boolean = false,
    val hewanId: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = StatusHewan.TERSEDIA,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null
) {
    val hargaPreview: String
        get() = harga.toLongOrNull()?.let { FormatData.rupiah(it) }.orEmpty()
}

class EntryViewModel(
    private val repositoryTernak: RepositoryTernak = ContainerApp.repositoryTernak
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryUiState())
    val uiState = _uiState.asStateFlow()

    private var started = false

    /** id = null berarti mode tambah, selain itu mode ubah. */
    fun start(id: Int?) {
        if (started) return
        started = true

        if (id == null || id <= 0) {
            _uiState.update { it.copy(isEditMode = false) }
            return
        }

        _uiState.update { it.copy(isEditMode = true, hewanId = id, isLoading = true) }
        viewModelScope.launch {
            repositoryTernak.getHewanById(id)
                .onSuccess { hewan ->
                    _uiState.update {
                        it.copy(
                            nama = hewan.nama,
                            jenis = hewan.jenis,
                            tanggalLahir = hewan.tanggalLahir,
                            harga = hewan.harga.toString(),
                            status = hewan.status,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message
                                ?: ContainerApp.string(R.string.repo_error_detail)
                        )
                    }
                }
        }
    }

    fun onNamaChange(value: String) {
        _uiState.update { it.copy(nama = value, namaError = null, error = null) }
    }

    fun onJenisChange(value: String) {
        _uiState.update { it.copy(jenis = value, jenisError = null, error = null) }
    }

    fun onTanggalChange(value: String) {
        _uiState.update { it.copy(tanggalLahir = value, tanggalError = null, error = null) }
    }

    fun onHargaChange(value: String) {
        val digitsOnly = value.filter { it.isDigit() }.take(12)
        _uiState.update { it.copy(harga = digitsOnly, hargaError = null, error = null) }
    }

    fun onStatusChange(value: String) {
        _uiState.update { it.copy(status = value) }
    }

    fun consumeError() {
        _uiState.update { it.copy(error = null) }
    }

    fun save() {
        val state = _uiState.value
        val namaError = if (state.nama.isBlank()) {
            ContainerApp.string(R.string.form_error_name)
        } else {
            null
        }
        val jenisError = if (state.jenis.isBlank()) {
            ContainerApp.string(R.string.form_error_type)
        } else {
            null
        }
        val tanggalError = when {
            state.tanggalLahir.isBlank() ->
                ContainerApp.string(R.string.form_error_birth_empty)

            !FormatData.isValidIsoDate(state.tanggalLahir) ->
                ContainerApp.string(R.string.form_error_birth_format)

            FormatData.isDateAfterToday(state.tanggalLahir) ->
                ContainerApp.string(R.string.form_error_birth_future)

            else -> null
        }
        val hargaValue = state.harga.toLongOrNull()
        val hargaError = when {
            state.harga.isBlank() ->
                ContainerApp.string(R.string.form_error_price_empty)

            hargaValue == null || hargaValue <= 0 ->
                ContainerApp.string(R.string.form_error_price_invalid)

            else -> null
        }

        if (namaError != null || jenisError != null || tanggalError != null || hargaError != null) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    tanggalError = tanggalError,
                    hargaError = hargaError
                )
            }
            return
        }

        _uiState.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            val result = if (state.isEditMode && state.hewanId != null) {
                repositoryTernak.updateHewan(
                    id = state.hewanId,
                    nama = state.nama,
                    jenis = state.jenis,
                    tanggalLahir = state.tanggalLahir,
                    harga = hargaValue!!,
                    status = state.status
                )
            } else {
                repositoryTernak.createHewan(
                    nama = state.nama,
                    jenis = state.jenis,
                    tanggalLahir = state.tanggalLahir,
                    harga = hargaValue!!,
                    status = state.status
                )
            }

            result
                .onSuccess {
                    _uiState.update { it.copy(isSaving = false, isSaved = true) }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = throwable.message
                                ?: ContainerApp.string(R.string.form_error_generic)
                        )
                    }
                }
        }
    }
}
