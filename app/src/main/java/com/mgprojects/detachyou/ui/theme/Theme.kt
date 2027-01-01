package com.mgprojects.detachyou.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightFallbackScheme = expressiveLightColorScheme().copy(
    primary = TealPrimary40,
    onPrimary = TealOnPrimary100,
    primaryContainer = TealContainer90,
    onPrimaryContainer = TealOnContainer10,
    secondary = SlateSecondary40,
    secondaryContainer = SlateContainer90,
    tertiary = AmberTertiary40,
    tertiaryContainer = AmberContainer90,
    background = NeutralSurfaceLight,
    surface = NeutralSurfaceLight,
    onSurface = NeutralOnSurfaceLight,
    surfaceVariant = NeutralSurfaceVariantLight,
)

private val DarkFallbackScheme = darkColorScheme(
    primary = TealPrimary80,
    onPrimary = TealOnPrimary20,
    primaryContainer = TealContainer30,
    onPrimaryContainer = TealOnContainer90,
    secondary = SlateSecondary80,
    secondaryContainer = SlateContainer30,
    tertiary = AmberTertiary80,
    tertiaryContainer = AmberContainer30,
    background = NeutralSurfaceDark,
    surface = NeutralSurfaceDark,
    onSurface = NeutralOnSurfaceDark,
    surfaceVariant = NeutralSurfaceVariantDark,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DetachYouTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        dark -> DarkFallbackScheme
        else -> LightFallbackScheme
    }
    MaterialExpressiveTheme(
        colorScheme = colors,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}