package com.mgprojects.detachyou.ui.common

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon

/** One row in a grouped menu. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NavRow(
    title: String,
    summary: String,
    icon: ImageVector,
    tone: Tone,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    polygon: RoundedPolygon = MaterialShapes.Cookie9Sided,
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        leadingContent = { IconBadge(icon, tone, size = 44.dp, polygon = polygon) },
        supportingContent = { Text(summary) },
        trailingContent = {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        },
    ) {
        Text(title)
    }
}