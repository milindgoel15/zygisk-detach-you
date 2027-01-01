package com.mgprojects.detachyou.ui.apps

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.apps.components.AppList
import com.mgprojects.detachyou.ui.apps.components.FilterRow
import com.mgprojects.detachyou.ui.apps.components.SearchField
import com.mgprojects.detachyou.ui.apps.components.SourceChips
import com.mgprojects.detachyou.ui.common.PageScaffold

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppsScreen(
    state: DetachUiState.Ready,
    viewModel: DetachViewModel,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
) {
    PageScaffold(
        title = stringResource(R.string.apps_title),
        snackbar = snackbar,
        onBack = onBack,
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
            FilterRow(state.filter, viewModel::onFilterChange)
            SourceChips(state, viewModel::onPlayStoreOnlyChange, viewModel::onShowSystemChange)
            AppList(state, viewModel::onToggle, Modifier.weight(1f))
        }
    }
}
