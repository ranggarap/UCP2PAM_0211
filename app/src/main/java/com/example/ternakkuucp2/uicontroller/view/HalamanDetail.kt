package com.example.ternakkuucp2.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.modeldata.FormatData
import com.example.ternakkuucp2.modeldata.Hewan
import com.example.ternakkuucp2.uicontroller.viewmodel.DetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    hewanId: Int,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        viewModel.load(hewanId)
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_appbar)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (state.hewan != null) {
                        TextButton(onClick = { onEdit(state.hewan!!.id) }) {
                            Text(text = stringResource(R.string.action_edit))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading && state.hewan == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.error != null && state.hewan == null -> {
                    EmptyState(
                        title = stringResource(R.string.detail_error_title),
                        subtitle = state.error.orEmpty(),
                        actionLabel = stringResource(R.string.action_retry),
                        onAction = viewModel::refresh,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.hewan != null -> {
                    InformasiHewan(
                        hewan = state.hewan!!,
                        onEdit = { onEdit(state.hewan!!.id) },
                        onDelete = { showDeleteDialog = true }
                    )
                }
            }
        }
    }

    if (showDeleteDialog && state.hewan != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.detail_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.detail_delete_message,
                        state.hewan?.nama.orEmpty()
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete()
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun InformasiHewan(
    hewan: Hewan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = dimensionResource(R.dimen.screen_padding_horizontal),
                vertical = dimensionResource(R.dimen.screen_padding_vertical)
            )
    ) {
        Text(
            text = hewan.nama,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_4)))
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.space_12)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            StatusBadge(status = hewan.status)
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_12)))

        Text(
            text = FormatData.rupiah(hewan.harga),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_20)))

        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_card)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(dimensionResource(R.dimen.space_16))
            ) {
                InfoRow(
                    label = stringResource(R.string.detail_id),
                    value = stringResource(R.string.detail_id_value, hewan.id)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(
                    label = stringResource(R.string.detail_birth_date),
                    value = FormatData.tanggalPanjang(hewan.tanggalLahir)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(
                    label = stringResource(R.string.detail_age),
                    value = FormatData.umur(hewan.tanggalLahir)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(
                    label = stringResource(R.string.detail_created),
                    value = FormatData.waktuLengkap(hewan.createdAt)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(
                    label = stringResource(R.string.detail_updated),
                    value = FormatData.waktuLengkap(hewan.updatedAt)
                )
            }
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_24)))

        Button(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_field))
        ) {
            Text(stringResource(R.string.detail_edit_button))
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_10)))

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.button_height)),
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_field))
        ) {
            Text(
                text = stringResource(R.string.detail_delete_button),
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.space_24)))
    }
}
