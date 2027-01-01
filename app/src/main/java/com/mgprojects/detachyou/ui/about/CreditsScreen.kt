package com.mgprojects.detachyou.ui.about

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.common.PageScaffold
import com.mgprojects.detachyou.ui.theme.Spacing

private data class Credit(
    val name: String,
    @StringRes val role: Int,
    val url: String,
)

private val credits = listOf(
    Credit("zygisk-detach by j-hc", R.string.credit_module, "https://github.com/j-hc/zygisk-detach"),
    Credit("zygisk-detach-app by j-hc", R.string.credit_app, "https://github.com/j-hc/zygisk-detach-app"),
    Credit("libsu by topjohnwu", R.string.credit_libsu, "https://github.com/topjohnwu/libsu"),
    Credit("Jetpack Compose", R.string.credit_compose, "https://developer.android.com/compose"),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CreditsScreen(snackbar: SnackbarHostState, onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current

    PageScaffold(
        title = stringResource(R.string.credits_title),
        snackbar = snackbar,
        onBack = onBack,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.Page),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            credits.forEachIndexed { index, credit ->
                SegmentedListItem(
                    // A device without a browser must not crash.
                    onClick = { runCatching { uriHandler.openUri(credit.url) } },
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = credits.size),
                    supportingContent = { Text(stringResource(credit.role)) },
                ) {
                    Text(credit.name)
                }
            }
        }
    }
}