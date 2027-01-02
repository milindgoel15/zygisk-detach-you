package com.mgprojects.detachyou.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon

/** Color coding: each tone has one meaning across the app. */
enum class Tone { PRIMARY, SECONDARY, TERTIARY, ERROR }

val Tone.container: Color
    @Composable get() = with(MaterialTheme.colorScheme) {
        when (this@container) {
            Tone.PRIMARY -> primaryContainer
            Tone.SECONDARY -> secondaryContainer
            Tone.TERTIARY -> tertiaryContainer
            Tone.ERROR -> errorContainer
        }
    }

val Tone.onContainer: Color
    @Composable get() = with(MaterialTheme.colorScheme) {
        when (this@onContainer) {
            Tone.PRIMARY -> onPrimaryContainer
            Tone.SECONDARY -> onSecondaryContainer
            Tone.TERTIARY -> onTertiaryContainer
            Tone.ERROR -> onErrorContainer
        }
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IconBadge(
    icon: ImageVector,
    tone: Tone,
    size: Dp = 40.dp,
    polygon: RoundedPolygon = MaterialShapes.Cookie9Sided,
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(tone.container, polygon.toShape()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(size / 2),
            tint = tone.onContainer,
        )
    }
}