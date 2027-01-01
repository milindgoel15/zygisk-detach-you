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
        val applying: Boolean = false,
        val moduleVersion: String? = null,
    ) : DetachUiState {
        val hasChanges: Boolean get() = selected != saved

        // Search and filter always apply together.
        val visibleApps: List<AppEntry> = apps.filter { app ->
            (filter == AppFilter.ALL || app.packageName in selected) &&
                (app.label.contains(query.trim(), ignoreCase = true) ||
                    app.packageName.contains(query.trim(), ignoreCase = true))
        }
    }
}
