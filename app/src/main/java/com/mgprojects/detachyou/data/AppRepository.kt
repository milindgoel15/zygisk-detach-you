package com.mgprojects.detachyou.data

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppRepository(private val packageManager: PackageManager) {

    /** Installed apps, plus detached packages that are no longer installed. */
    suspend fun apps(detached: Set<String>): List<AppEntry> = withContext(Dispatchers.IO) {
        val installed = packageManager.getInstalledPackages(0).mapNotNull { info ->
            info.applicationInfo?.let {
                val fromPlay = installerOf(info.packageName) == PLAY_STORE
                // Updated or Play installed system apps still count as user apps.
                val preinstalled = it.flags and ApplicationInfo.FLAG_SYSTEM != 0 &&
                    it.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP == 0
                AppEntry(
                    packageName = info.packageName,
                    label = packageManager.getApplicationLabel(it).toString(),
                    isSystem = preinstalled && !fromPlay,
                    fromPlayStore = fromPlay,
                )
            }
        }
        val known = installed.mapTo(HashSet()) { it.packageName }
        val missing = (detached - known).map { AppEntry(it, it, installed = false) }
        (installed + missing).sortedWith(
            compareBy<AppEntry> { it.packageName !in detached }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.label }
        )
    }

    private fun installerOf(packageName: String): String? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            packageManager.getInstallSourceInfo(packageName).installingPackageName
        } else {
            @Suppress("DEPRECATION")
            packageManager.getInstallerPackageName(packageName)
        }
    }.getOrNull()

    private companion object {
        const val PLAY_STORE = "com.android.vending"
    }
}
