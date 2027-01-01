package com.mgprojects.detachyou.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
            NavRow(
                title = stringResource(R.string.license_title),
                summary = stringResource(R.string.license_summary),
                icon = Icons.AutoMirrored.Filled.List,
                tone = Tone.TERTIARY,
                index = 0,
                count = 2,
                onClick = onOpenLicense,
            )
            NavRow(
                title = stringResource(R.string.credits_title),
                summary = stringResource(R.string.credits_summary),
                icon = Icons.Filled.Person,
                tone = Tone.SECONDARY,
                index = 1,
                count = 2,
                onClick = onOpenCredits,
            )
        }
    }
}