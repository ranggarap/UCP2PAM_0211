package com.example.ternakkuucp2.uicontroller.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakkuucp2.R
import com.example.ternakkuucp2.modeldata.FormatData
import com.example.ternakkuucp2.modeldata.Hewan
import com.example.ternakkuucp2.uicontroller.viewmodel.HomeViewModel
import com.example.ternakkuucp2.uicontroller.viewmodel.StatusFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    onAddHewan: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val displayName = if (state.username.isBlank()) {
        stringResource(R.string.home_default_user)
    } else {
        state.username
    }

    // Muat ulang katalog setiap kali layar ini aktif kembali (mis. setelah tambah/ubah).
    val hasData by rememberUpdatedState(state.hewanList.isNotEmpty())
    LifecycleResumeEffect(Unit) {
        viewModel.loadHewan(isRefresh = hasData)
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.home_greeting, displayName),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.home_hewan_count, state.hewanList.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text(text = stringResource(R.string.action_logout))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddHewan,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(stringResource(R.string.action_add_hewan))
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = dimensionResource(R.dimen.screen_padding_horizontal),
                    end = dimensionResource(R.dimen.screen_padding_horizontal),
                    top = dimensionResource(R.dimen.space_8),
                    bottom = dimensionResource(R.dimen.content_bottom_padding)
                ),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.space_10)
                )
            ) {
                item {
                    TernakTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        label = stringResource(R.string.home_search_label),
                        placeholder = stringResource(R.string.home_search_placeholder)
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            dimensionResource(R.dimen.space_8)
                        )
                    ) {
                        StatusFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = state.filter == filter,
                                onClick = { viewModel.onFilterChange(filter) },
                                label = { Text(stringResource(filter.labelRes)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                if (state.error != null && state.hewanList.isNotEmpty()) {
                    item {
                        Text(
                            text = state.error.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                when {
                    state.isLoading && state.hewanList.isEmpty() -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        vertical = dimensionResource(R.dimen.space_48)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    state.error != null && state.hewanList.isEmpty() -> {
                        item {
                            EmptyState(
                                title = stringResource(R.string.home_load_error_title),
                                subtitle = state.error.orEmpty(),
                                actionLabel = stringResource(R.string.action_retry),
                                onAction = { viewModel.loadHewan(isRefresh = false) }
                            )
                        }
                    }

                    state.filteredList.isEmpty() -> {
                        val isDefaultView = state.searchQuery.isBlank() &&
                            state.filter == StatusFilter.SEMUA
                        item {
                            EmptyState(
                                title = stringResource(
                                    if (isDefaultView) R.string.home_empty_title
                                    else R.string.home_not_found_title
                                ),
                                subtitle = stringResource(
                                    if (isDefaultView) R.string.home_empty_subtitle
                                    else R.string.home_not_found_subtitle
                                ),
                                actionLabel = if (isDefaultView) {
                                    stringResource(R.string.action_add_hewan)
                                } else {
                                    null
                                },
                                onAction = if (isDefaultView) onAddHewan else null
                            )
                        }
                    }

                    else -> {
                        items(items = state.filteredList, key = { it.id }) { hewan ->
                            KartuHewan(
                                hewan = hewan,
                                onClick = { onOpenDetail(hewan.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
