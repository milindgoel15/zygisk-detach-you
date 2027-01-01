package com.mgprojects.detachyou.ui.apps

import androidx.annotation.StringRes
import com.mgprojects.detachyou.data.AppEntry

enum class AppFilter { ALL, DETACHED }

sealed interface DetachUiState {
    data object Loading : DetachUiState

    data class Error(
        @StringRes val message: Int,
        val canReset: Boolean = false,
    ) : DetachUiState

    data class Ready(
        val apps: List<AppEntry>,
        val saved: Set<String>,
        val selected: Set<String> = saved,
        val query: String = "",
        val filter: AppFilter = AppFilter.ALL,
        val playStoreOnly: Boolean = false,
        val showSystem: Boolean = false,
        val applying: Boolean = false,
        val moduleVersion: String? = null,
    ) : DetachUiState {
        val hasChanges: Boolean get() = selected != saved

        // Search and filter always apply together.
        val visibleApps: List<AppEntry> = apps.filter { app ->
            (filter == AppFilter.ALL || app.packageName in selected) &&
                // Detached apps are never hidden by these two.
                (app.packageName in saved || app.packageName in selected ||
                    ((showSystem || !app.isSystem) && (!playStoreOnly || app.fromPlayStore))) &&
                (app.label.contains(query.trim(), ignoreCase = true) ||
                    app.packageName.contains(query.trim(), ignoreCase = true))
        }
    }
}
