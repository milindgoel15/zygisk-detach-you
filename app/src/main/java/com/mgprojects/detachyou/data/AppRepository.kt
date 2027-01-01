package com.mgprojects.detachyou.data

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val packageManager: PackageManager) {

    /** Installed apps, plus detached packages that are no longer installed. */
    suspend fun apps(detached: Set<String>): List<AppEntry> = withContext(Dispatchers.IO) {
        val installed = packageManager.getInstalledPackages(0).mapNotNull { info ->
            info.applicationInfo?.let {
                AppEntry(info.packageName, packageManager.getApplicationLabel(it).toString())
            }
        }
        val known = installed.mapTo(HashSet()) { it.packageName }
        val missing = (detached - known).map { AppEntry(it, it, installed = false) }
        (installed + missing).sortedWith(
            compareBy<AppEntry> { it.packageName !in detached }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
        )
    }
}
