package com.mgprojects.detachyou

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.mgprojects.detachyou.ui.apps.DetachUiState
import com.mgprojects.detachyou.ui.apps.DetachViewModel
import com.mgprojects.detachyou.ui.navigation.AppNavigation
import com.mgprojects.detachyou.ui.theme.DetachYouTheme
import com.topjohnwu.superuser.Shell

class MainActivity : ComponentActivity() {
    private val viewModel: DetachViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // Must be called before super.onCreate.
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Hold the splash until root and apps are loaded.
        splash.setKeepOnScreenCondition { viewModel.state.value is DetachUiState.Loading }
        setContent {
            DetachYouTheme {
                AppNavigation(viewModel)
            }
        }
    }

    private companion object {
        // Must run before the first shell is created.
        init {
            Shell.setDefaultBuilder(Shell.Builder.create().setFlags(Shell.FLAG_MOUNT_MASTER))
        }
    }
}