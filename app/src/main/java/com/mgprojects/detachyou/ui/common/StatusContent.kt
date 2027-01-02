package com.mgprojects.detachyou.ui.common

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.apps.DetachUiState
import com.mgprojects.detachyou.ui.theme.Spacing

private enum class RootManager(
    val label: String,
    val packageName: String,
    val steps: List<Int>,
) {
    MAGISK(
        "Magisk",
        "com.topjohnwu.magisk",
        listOf(R.string.magisk_step_1, R.string.magisk_step_2, R.string.root_step_return),
    ),
    KERNELSU(
        "KernelSU",
        "me.weishu.kernelsu",
        listOf(R.string.ksu_step_1, R.string.ksu_step_2, R.string.root_step_return),
    ),
    APATCH(
        "APatch",
        "me.bmax.apatch",
        listOf(R.string.apatch_step_1, R.string.apatch_step_2, R.string.root_step_return),
    ),
}

private fun Context.launchIntent(manager: RootManager): Intent? =
    packageManager.getLaunchIntentForPackage(manager.packageName)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        ContainedLoadingIndicator()
    }
}

@Composable
fun ErrorContent(
    error: DetachUiState.Error,
    onRetry: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (error.message == R.string.error_no_root) {
        NoRootContent(onRetry, modifier)
    } else {
        GenericError(error.message, error.canReset, onRetry, onReset, modifier)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NoRootContent(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    // Preselect the manager found on this device. Hidden managers are not found.
    val detected = remember {
        RootManager.entries.firstOrNull { context.launchIntent(it) != null }
    }
    var manager by rememberSaveable { mutableStateOf(detected ?: RootManager.MAGISK) }
    val launch = remember(manager) { context.launchIntent(manager) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.Page),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            HeroShape(
                polygon = MaterialShapes.SoftBurst,
                color = MaterialTheme.colorScheme.errorContainer,
                size = 184.dp,
            ) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
            Text(
                stringResource(R.string.root_title),
                style = MaterialTheme.typography.headlineMediumEmphasized,
                textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.root_explanation),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            RootManager.entries.forEachIndexed { index, item ->
                ToggleButton(
                    checked = item == manager,
                    onCheckedChange = { manager = item },
                    modifier = Modifier
                        .weight(1f)
                        .semantics { role = Role.RadioButton },
                    shapes = when (index) {
                        0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                        RootManager.entries.lastIndex ->
                            ButtonGroupDefaults.connectedTrailingButtonShapes()
                        else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                    },
                ) {
                    Text(item.label, maxLines = 1)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            manager.steps.forEachIndexed { index, step ->
                StepCard(number = index + 1, count = manager.steps.size, text = step)
            }
        }

        launch?.let { intent ->
            Button(
                onClick = { runCatching { context.startActivity(intent) } },
                shapes = ButtonDefaults.shapes(),
                modifier = Modifier.actionSize(),
            ) {
                Text(stringResource(R.string.open_manager, manager.label))
            }
        }
        FilledTonalButton(
            onClick = onRetry,
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.actionSize(),
        ) {
            Text(stringResource(R.string.check_again))
        }
        Text(
            stringResource(R.string.root_still_failing),
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StepCard(number: Int, count: Int, @StringRes text: Int) {
    // One color and shape per step.
    val (tone, polygon) = when (number) {
        1 -> Tone.PRIMARY to MaterialShapes.Cookie4Sided
        2 -> Tone.SECONDARY to MaterialShapes.Pentagon
        else -> Tone.TERTIARY to MaterialShapes.Clover8Leaf
    }
    SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index = number - 1, count = count),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(tone.container, polygon.toShape()),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    number.toString(),
                    color = tone.onContainer,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
            }
        },
    ) {
        Text(stringResource(text))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun GenericError(
    @StringRes message: Int,
    canReset: Boolean,
    onRetry: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Spacing.Page),
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = Tone.ERROR.container),
        ) {
            HeroBody(title = stringResource(message), icon = Icons.Filled.Warning)
        }
        Button(onClick = onRetry, shapes = ButtonDefaults.shapes(), modifier = Modifier.actionSize()) {
            Text(stringResource(R.string.retry))
        }
        if (canReset) {
            TextButton(onClick = onReset, shapes = ButtonDefaults.shapes(), modifier = Modifier.actionSize()) {
                Text(stringResource(R.string.reset_list))
            }
        }
    }
}

private fun Modifier.actionSize() = this
    .fillMaxWidth()
    .heightIn(min = 56.dp)

/** Centered header shared by the error cards. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HeroBody(title: String, message: String? = null, icon: ImageVector = Icons.Filled.Lock) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(Spacing.Card),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        IconBadge(icon, Tone.ERROR, size = 72.dp)
        Text(
            title,
            style = MaterialTheme.typography.headlineMediumEmphasized,
            textAlign = TextAlign.Center,
        )
        message?.let { Text(it, textAlign = TextAlign.Center) }
    }
}