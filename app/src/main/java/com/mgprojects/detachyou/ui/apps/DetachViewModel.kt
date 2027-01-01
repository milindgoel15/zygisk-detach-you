package com.mgprojects.detachyou.ui.apps

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mgprojects.detachyou.R
import com.mgprojects.detachyou.data.AppRepository
import com.mgprojects.detachyou.data.DetachModule
import com.mgprojects.detachyou.data.ModuleStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetachViewModel(application: Application) : AndroidViewModel(application) {

    private val module = DetachModule()
    private val repository = AppRepository(application.packageManager)

    private val _state = MutableStateFlow<DetachUiState>(DetachUiState.Loading)
    val state = _state.asStateFlow()

    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        _state.value = DetachUiState.Loading
        viewModelScope.launch {
            _state.value = try {
                when (module.status()) {
                    ModuleStatus.NO_ROOT -> DetachUiState.Error(R.string.error_no_root)
                    ModuleStatus.NOT_INSTALLED -> DetachUiState.Error(R.string.error_no_module)
                    ModuleStatus.READY -> readApps()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                DetachUiState.Error(R.string.error_load)
            }
        }
    }

    private suspend fun readApps(): DetachUiState {
        val detached = try {
            module.detachedPackages()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Never wipe the list without asking.
            return DetachUiState.Error(R.string.error_list, canReset = true)
        }
        return DetachUiState.Ready(
            apps = repository.apps(detached),
            saved = detached,
            moduleVersion = module.version(),
        )
    }

    fun resetList() = runAction(R.string.error_apply) {
        module.reset()
        load()
    }

    fun onQueryChange(query: String) = updateReady { it.copy(query = query) }

    fun onFilterChange(filter: AppFilter) = updateReady { it.copy(filter = filter) }

    fun onPlayStoreOnlyChange(enabled: Boolean) = updateReady { it.copy(playStoreOnly = enabled) }

    fun onShowSystemChange(enabled: Boolean) = updateReady { it.copy(showSystem = enabled) }

    fun onToggle(packageName: String, detached: Boolean) = updateReady {
        if (it.applying) return@updateReady it
        it.copy(selected = if (detached) it.selected + packageName else it.selected - packageName)
    }

    fun apply() {
        val current = _state.value as? DetachUiState.Ready ?: return
        if (current.applying || !current.hasChanges) return
        updateReady { it.copy(applying = true) }
        runAction(R.string.error_apply) {
            module.setDetached(current.selected)
            updateReady { it.copy(saved = current.selected) }
            _messages.send(R.string.applied)
        }
    }

    private fun runAction(@StringRes failure: Int, action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _messages.send(failure)
            } finally {
                updateReady { it.copy(applying = false) }
            }
        }
    }

    private fun updateReady(transform: (DetachUiState.Ready) -> DetachUiState.Ready) {
        _state.update { if (it is DetachUiState.Ready) transform(it) else it }
    }
}
