package com.mgprojects.detachyou.ui.apps.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.apps.DetachUiState
import com.mgprojects.detachyou.ui.theme.Spacing

@Composable
fun SourceChips(
    state: DetachUiState.Ready,
    onPlayStoreOnlyChange: (Boolean) -> Unit,
    onShowSystemChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Page),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Chip(R.string.chip_play_store, state.playStoreOnly, onPlayStoreOnlyChange)
        Chip(R.string.chip_system_apps, state.showSystem, onShowSystemChange)
    }
}

@Composable
private fun Chip(label: Int, selected: Boolean, onChange: (Boolean) -> Unit) {
    FilterChip(
        selected = selected,
        onClick = { onChange(!selected) },
        label = { Text(stringResource(label)) },
        leadingIcon = if (!selected) null else {
            {                Icon(Icons.Filled.Check, contentDescription = null)
            }
        },
    )
}
