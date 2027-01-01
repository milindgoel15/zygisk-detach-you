package com.mgprojects.detachyou.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mgprojects.detachyou.ui.about.AboutScreen
import com.mgprojects.detachyou.ui.about.CreditsScreen
import com.mgprojects.detachyou.ui.about.LicenseScreen
import com.mgprojects.detachyou.ui.apps.AppsScreen
import com.mgprojects.detachyou.ui.apps.DetachUiState
import com.mgprojects.detachyou.ui.apps.DetachViewModel
import com.mgprojects.detachyou.ui.home.HomeScreen

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppNavigation(viewModel: DetachViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var screen by rememberSaveable { mutableStateOf(Screen.HOME) }
    val stateHolder = rememberSaveableStateHolder()
    val snackbar = remember { SnackbarHostState() }

    // proandroiddev.com/jetpack-compose-why-you-shouldnt-use-localcontext-for-strings-4d4c372b14ab
    val resources = LocalResources.current
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { snackbar.showSnackbar(resources.getString(it)) }
    }

    fun back() {
        screen = screen.parent ?: Screen.HOME
    }
    BackHandler(enabled = screen.parent != null) { back() }

    val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val fade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            val direction = if (targetState.depth > initialState.depth) 1 else -1
            (slideInHorizontally(slide) { direction * it / 4 } + fadeIn(fade)) togetherWith
                (slideOutHorizontally(slide) { -direction * it / 4 } + fadeOut(fade))
        },
        label = "page",
    ) { page ->
        // Keeps scroll position per page.
        stateHolder.SaveableStateProvider(page.name) {
            when (page) {
                Screen.APPS -> {
                    val ready = state as? DetachUiState.Ready
                    if (ready != null) {
                        AppsScreen(ready, viewModel, snackbar, onBack = ::back)
                    } else {
                        // Data is gone after process death. Go home.
                        LaunchedEffect(Unit) { screen = Screen.HOME }
                    }
                }
                Screen.HOME -> HomeScreen(
                    state = state,
                    snackbar = snackbar,
                    onRetry = viewModel::load,
                    onReset = viewModel::resetList,
                    onOpenApps = { screen = Screen.APPS },
                    onOpenAbout = { screen = Screen.ABOUT },
                )
                Screen.ABOUT -> AboutScreen(
                    snackbar = snackbar,
                    onBack = ::back,
                    onOpenLicense = { screen = Screen.LICENSE },
                    onOpenCredits = { screen = Screen.CREDITS },
                )
                Screen.LICENSE -> LicenseScreen(snackbar, onBack = ::back)
                Screen.CREDITS -> CreditsScreen(snackbar, onBack = ::back)
            }
        }
    }
}
