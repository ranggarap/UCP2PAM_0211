package com.example.ternakkuucp2.uicontroller.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakkuucp2.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.ternakkuucp2.modeldata.FormatData
import com.example.ternakkuucp2.modeldata.StatusHewan
import com.example.ternakkuucp2.uicontroller.viewmodel.EntryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanEntry(
    hewanId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EntryViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDatePicker by remember { mutableStateOf(false) }
    val jenisOptions = stringArrayResource(R.array.jenis_hewan_options)

    // Tanggal yang bisa dipilih maksimal hari ini, besok dan sesudahnya abu-abu.
    val todayString = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
    val selectableDates = remember(todayString) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val maxMillis = FormatData.dateToMillis(todayString) ?: return true
                return utcTimeMillis <= maxMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= Calendar.getInstance().get(Calendar.YEAR)
            }
        }
    }

    LaunchedEffect(hewanId) {
        viewModel.start(hewanId)
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.isEditMode) R.string.form_title_edit
                            else R.string.form_title_add
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .padding(
                            horizontal = dimensionResource(R.dimen.screen_padding_horizontal),
                            vertical = dimensionResource(R.dimen.screen_padding_vertical)
                        )
                ) {
                    TernakTextField(
                        value = state.nama,
                        onValueChange = viewModel::onNamaChange,
                        label = stringResource(R.string.form_name_label),
                        placeholder = stringResource(R.string.form_name_placeholder),
                        isError = state.namaError != null,
                        errorMessage = state.namaError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_16)))

                    Text(
                        text = stringResource(R.string.form_type_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_8)))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.space_8)
                        )
                    ) {
                        jenisOptions.forEach { jenis ->
                            FilterChip(
                                selected = state.jenis.equals(jenis, ignoreCase = true),
                                onClick = { viewModel.onJenisChange(jenis) },
                                label = { Text(jenis) },
                                colors = chipColors()
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_8)))
                    TernakTextField(
                        value = state.jenis,
                        onValueChange = viewModel::onJenisChange,
                        label = stringResource(R.string.form_type_label_manual),
                        placeholder = stringResource(R.string.form_type_placeholder),
                        isError = state.jenisError != null,
                        errorMessage = state.jenisError,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_16)))

                    TernakTextField(
                        value = state.tanggalLahir,
                        onValueChange = viewModel::onTanggalChange,
                        label = stringResource(R.string.form_birth_label),
                        placeholder = stringResource(R.string.form_birth_placeholder),
                        readOnly = true,
                        isError = state.tanggalError != null,
                        errorMessage = state.tanggalError,
                        trailingContent = {
                            TextButton(onClick = { showDatePicker = true }) {
                                Text(text = stringResource(R.string.action_pick))
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_16)))

                    TernakTextField(
                        value = state.harga,
                        onValueChange = viewModel::onHargaChange,
                        label = stringResource(R.string.form_price_label),
                        placeholder = stringResource(R.string.form_price_placeholder),
                        isError = state.hargaError != null,
                        errorMessage = state.hargaError,
                        supportingText = if (state.hargaPreview.isNotBlank()) {
                            stringResource(R.string.form_price_preview, state.hargaPreview)
                        } else {
                            stringResource(R.string.form_price_helper)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        )
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_16)))

                    Text(
                        text = stringResource(R.string.form_status_label),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_8)))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.space_8)
                        )
                    ) {
                        FilterChip(
                            selected = state.status.equals(StatusHewan.TERSEDIA, ignoreCase = true),
                            onClick = { viewModel.onStatusChange(StatusHewan.TERSEDIA) },
                            label = { Text(stringResource(R.string.status_available)) },
                            colors = chipColors()
                        )
                        FilterChip(
                            selected = state.status.equals(StatusHewan.TERJUAL, ignoreCase = true),
                            onClick = { viewModel.onStatusChange(StatusHewan.TERJUAL) },
                            label = { Text(stringResource(R.string.status_sold)) },
                            colors = chipColors()
                        )
                    }

                    if (state.error != null) {
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_12)))
                        Text(
                            text = state.error.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_24)))

                    PrimaryButton(
                        text = stringResource(
                            if (state.isEditMode) R.string.action_save_changes
                            else R.string.action_add_hewan
                        ),
                        onClick = viewModel::save,
                        isLoading = state.isSaving
                    )

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_24)))
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = FormatData.dateToMillis(state.tanggalLahir)
            ?.takeIf { !FormatData.isDateAfterToday(state.tanggalLahir) }
            ?: FormatData.dateToMillis(todayString)
            ?: System.currentTimeMillis()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = selectableDates
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            viewModel.onTanggalChange(FormatData.millisToDate(millis))
                        }
                        showDatePicker = false
                    }
                ) { Text(stringResource(R.string.action_pick)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primary,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
)
