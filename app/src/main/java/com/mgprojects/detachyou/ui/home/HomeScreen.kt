package com.mgprojects.detachyou.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.apps.DetachUiState
import com.mgprojects.detachyou.ui.common.ErrorContent
import com.mgprojects.detachyou.ui.common.HeroShape
import com.mgprojects.detachyou.ui.common.LoadingContent
import com.mgprojects.detachyou.ui.common.NavRow
import com.mgprojects.detachyou.ui.common.PageScaffold
import com.mgprojects.detachyou.ui.common.Tone
import com.mgprojects.detachyou.ui.common.container
import com.mgprojects.detachyou.ui.common.onContainer
import com.mgprojects.detachyou.ui.theme.Spacing

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    state: DetachUiState,
    snackbar: SnackbarHostState,
    onRetry: () -> Unit,
    onReset: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenAbout: () -> Unit,
) {
    PageScaffold(title = stringResource(R.string.app_name), snackbar = snackbar) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.Page),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            when (state) {
                DetachUiState.Loading -> LoadingContent(
                    Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                is DetachUiState.Error ->
                    ErrorContent(state, onRetry, onReset, Modifier.fillMaxWidth())
                is DetachUiState.Ready -> {
                    StatusCard(state)
                    Spacer(Modifier.height(Spacing.Small))
                    StatTiles(state)
                }
            }
            Spacer(Modifier.height(Spacing.Page))

            // The app list needs a working module.
            val ready = state as? DetachUiState.Ready
            val count = if (ready != null) 2 else 1
            if (ready != null) {
                NavRow(
                    title = stringResource(R.string.apps_title),
                    summary = stringResource(
                        if (ready.hasChanges) R.string.unsaved_changes else R.string.apps_summary
                    ),
                    icon = Icons.AutoMirrored.Filled.List,
                    tone = Tone.PRIMARY,
                    polygon = MaterialShapes.Clover4Leaf,
                    index = 0,
                    count = count,
                    onClick = onOpenApps,
                )
            }
            NavRow(
                title = stringResource(R.string.about_title),
                summary = stringResource(R.string.about_summary),
                icon = Icons.Filled.Info,
                tone = Tone.SECONDARY,
                polygon = MaterialShapes.Sunny,
                index = count - 1,
                count = count,
                onClick = onOpenAbout,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusCard(state: DetachUiState.Ready) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colors.primaryContainer),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Card),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            HeroShape(MaterialShapes.Cookie12Sided, colors.primary, size = 176.dp) {
                Text(
                    state.saved.size.toString(),
                    style = MaterialTheme.typography.displayLargeEmphasized,
                    color = colors.onPrimary,
                )
            }
            Text(
                pluralStringResource(R.plurals.detached_label, state.saved.size),
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
            Text(
                state.moduleVersion?.let { stringResource(R.string.module_active_version, it) }
                    ?: stringResource(R.string.module_active),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun StatTiles(state: DetachUiState.Ready) {
    val userApps = remember(state.apps) { state.apps.count { it.installed && !it.isSystem } }
    val pending = (state.selected - state.saved).size + (state.saved - state.selected).size
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        StatTile(userApps, R.string.stat_user_apps, Tone.SECONDARY, Modifier.weight(1f))
        StatTile(pending, R.string.stat_pending, Tone.TERTIARY, Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatTile(value: Int, label: Int, tone: Tone, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.largeIncreased,
        colors = CardDefaults.cardColors(
            containerColor = tone.container,
            contentColor = tone.onContainer,
        ),
    ) {
        Column(Modifier.padding(Spacing.Card)) {
            Text(value.toString(), style = MaterialTheme.typography.headlineLargeEmphasized)
            Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
        }
    }
}