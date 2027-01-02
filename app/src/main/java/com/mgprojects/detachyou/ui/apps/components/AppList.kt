package com.mgprojects.detachyou.ui.apps.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.apps.AppFilter
import com.mgprojects.detachyou.ui.apps.DetachUiState
import com.mgprojects.detachyou.ui.theme.Spacing

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppList(
    state: DetachUiState.Ready,
    onToggle: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val apps = state.visibleApps
    if (apps.isEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val onlyDetached = state.filter == AppFilter.DETACHED && state.query.isBlank()
            Text(
                stringResource(
                    if (onlyDetached) R.string.empty_detached else R.string.empty_search
                ),
                style = MaterialTheme.typography.titleMedium,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        // Bottom space keeps the last row clear of the button.
        contentPadding = PaddingValues(
            start = Spacing.Page,
            top = Spacing.Small,
            end = Spacing.Page,
            bottom = 112.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        item(key = "count", contentType = "count") {
            Text(
                pluralStringResource(R.plurals.showing_apps, apps.size, apps.size),
                modifier = Modifier.padding(start = Spacing.Page, bottom = Spacing.Small),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        itemsIndexed(
            items = apps,
            key = { _, app -> app.packageName },
            contentType = { _, _ -> "app" },
        ) { index, app ->
            val checked = app.packageName in state.selected
            SegmentedListItem(
                checked = checked,
                onCheckedChange = { onToggle(app.packageName, it) },
                enabled = !state.applying,
                shapes = ListItemDefaults.segmentedShapes(index = index, count = apps.size),
                leadingContent = { AppIcon(app) },
                supportingContent = {
                    Text(
                        if (app.installed) app.packageName
                        else stringResource(R.string.not_installed),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                trailingContent = {
                    Switch(
                        checked = checked,
                        onCheckedChange = null,
                        thumbContent = if (!checked) null else {
                            {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(SwitchDefaults.IconSize),
                                )
                            }
                        },
                    )
                },
            ) {
                Text(app.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}