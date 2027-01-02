package com.mgprojects.detachyou.ui.apps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.apps.components.AppList
import com.mgprojects.detachyou.ui.apps.components.FilterRow
import com.mgprojects.detachyou.ui.apps.components.SearchField
import com.mgprojects.detachyou.ui.apps.components.SourceChips

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsScreen(
    state: DetachUiState.Ready,
    viewModel: DetachViewModel,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
) {
    val background = MaterialTheme.colorScheme.surfaceContainer

    // A compact bar leaves room for filters and apps.
    Scaffold(
        containerColor = background,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.apps_title)) },
                navigationIcon = {
                    FilledTonalIconButton(
                        onClick = onBack,
                        shapes = IconButtonDefaults.shapes(),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = background),
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            if (state.hasChanges) {
                MediumExtendedFloatingActionButton(
                    text = { Text(stringResource(R.string.apply)) },
                    icon = { Icon(Icons.Filled.Check, contentDescription = null) },
                    onClick = viewModel::apply,
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SearchField(state.query, viewModel::onQueryChange)
            FilterRow(
                selected = state.filter,
                allCount = state.apps.size,
                detachedCount = state.selected.size,
                onSelect = viewModel::onFilterChange,
            )
            SourceChips(state, viewModel::onPlayStoreOnlyChange, viewModel::onShowSystemChange)
            AppList(state, viewModel::onToggle, Modifier.weight(1f))
        }
    }
}
