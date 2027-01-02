package com.mgprojects.detachyou.ui.about

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.common.NavRow
import com.mgprojects.detachyou.ui.common.PageScaffold
import com.mgprojects.detachyou.ui.common.Tone
import com.mgprojects.detachyou.ui.theme.Spacing

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AboutScreen(
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onOpenLicense: () -> Unit,
    onOpenCredits: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    // A device without a browser must not crash.
    val open: (String) -> Unit = { url -> runCatching { uriHandler.openUri(url) } }
    val version = remember {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }

    PageScaffold(
        title = stringResource(R.string.about_title),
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
            Column(
                modifier = Modifier.padding(bottom = Spacing.Page),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                )
                Text(stringResource(R.string.app_version, version))
                Text(stringResource(R.string.about_description))
            }
            SectionTitle(R.string.section_developer)
            NavRow(
                title = Links.DEVELOPER_NAME,
                summary = stringResource(R.string.developer_summary),
                icon = Icons.Filled.AccountCircle,
                tone = Tone.PRIMARY,
                index = 0,
                count = 1,
                onClick = { open(Links.WEBSITE) },
            )

            SectionTitle(R.string.section_project)
            NavRow(
                title = stringResource(R.string.source_title),
                summary = stringResource(R.string.source_summary),
                icon = Icons.Filled.Build,
                tone = Tone.PRIMARY,
                index = 0,
                count = 3,
                onClick = { open(Links.GITHUB_REPO) },
            )
            NavRow(
                title = stringResource(R.string.license_title),
                summary = stringResource(R.string.license_summary),
                icon = Icons.AutoMirrored.Filled.List,
                tone = Tone.TERTIARY,
                index = 1,
                count = 3,
                onClick = onOpenLicense,
            )
            NavRow(
                title = stringResource(R.string.credits_title),
                summary = stringResource(R.string.credits_summary),
                icon = Icons.Filled.Person,
                tone = Tone.SECONDARY,
                index = 2,
                count = 3,
                onClick = onOpenCredits,
            )

            SectionTitle(R.string.section_support)
            SupportButtons(
                onPayPal = { open(Links.PAYPAL) },
                onCoffee = { open(Links.BUY_ME_A_COFFEE) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionTitle(@StringRes title: Int) {
    Text(
        stringResource(title),
        modifier = Modifier.padding(
            start = Spacing.Page,
            top = Spacing.Page,
            bottom = Spacing.Small,
        ),
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SupportButtons(onPayPal: () -> Unit, onCoffee: () -> Unit) {
    val size = Modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Button(onClick = onPayPal, shapes = ButtonDefaults.shapes(), modifier = size) {
            Icon(Icons.Filled.Favorite, contentDescription = null)
            Spacer(Modifier.width(Spacing.Small))
            Text(stringResource(R.string.donate_paypal))
        }
        FilledTonalButton(onClick = onCoffee, shapes = ButtonDefaults.shapes(), modifier = size) {
            Icon(painterResource(R.drawable.ic_coffee), contentDescription = null)
            Spacer(Modifier.width(Spacing.Small))
            Text(stringResource(R.string.donate_coffee))
        }
    }
}