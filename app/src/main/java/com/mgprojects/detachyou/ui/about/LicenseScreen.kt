package com.mgprojects.detachyou.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.ui.common.PageScaffold
import com.mgprojects.detachyou.ui.theme.Spacing

@Composable
fun LicenseScreen(snackbar: SnackbarHostState, onBack: () -> Unit) {
    val resources = LocalContext.current.resources
    val paragraphs = remember {
        resources.openRawResource(R.raw.license).bufferedReader().use { it.readText() }
            .split(Regex("\n\\s*\n"))
            .map { block -> block.lines().joinToString(" ") { it.trim() }.trim() }
            .filter { it.isNotEmpty() }
    }

    PageScaffold(
        title = stringResource(R.string.license_title),
        snackbar = snackbar,
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(Spacing.Page),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            items(paragraphs) { Text(it, style = MaterialTheme.typography.bodyMedium) }
        }
    }
}