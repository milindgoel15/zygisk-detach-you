package com.mgprojects.detachyou.data

import com.topjohnwu.superuser.Shell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val BINARY = "/data/adb/modules/zygisk-detach/detach"
private const val MODULE_PROP = "/data/adb/modules/zygisk-detach/module.prop"

enum class ModuleStatus { READY, NO_ROOT, NOT_INSTALLED }

/** All root access to the zygisk-detach module goes through here. */
class DetachModule {

    suspend fun status(): ModuleStatus = withContext(Dispatchers.IO) {
        // A cached non-root shell would make Retry useless.
        Shell.getCachedShell()?.takeUnless { it.isRoot }?.close()
        when {
            !Shell.getShell().isRoot -> ModuleStatus.NO_ROOT
            !Shell.cmd("test -f $BINARY").exec().isSuccess -> ModuleStatus.NOT_INSTALLED
            else -> ModuleStatus.READY
        }
    }

    /** Module version from module.prop, or null if unreadable. */
    suspend fun version(): String? = withContext(Dispatchers.IO) {
        Shell.cmd("grep '^version=' $MODULE_PROP").exec().out
            .firstOrNull()?.substringAfter('=')
    }

    suspend fun detachedPackages(): Set<String> =
        run("$BINARY list").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    /** Replaces the whole detach list. */
    suspend fun setDetached(packages: Set<String>) {
        if (packages.isEmpty()) {
            reset()
        } else {
            run("$BINARY detachall " + packages.joinToString(" ") { it.shellQuoted() })
        }
    }

    suspend fun reset() {
        run("$BINARY reset")
    }

    private suspend fun run(command: String): List<String> = withContext(Dispatchers.IO) {
        val result = Shell.cmd(command).exec()
        check(result.isSuccess) { "Command failed with code ${result.code}" }
        result.out
    }

    private fun String.shellQuoted() = "'" + replace("'", "'\\''") + "'"
}
