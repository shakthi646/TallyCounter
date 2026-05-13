package com.ksp.tallycounter.presentation.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ksp.tallycounter.billing.BillingManager
import com.ksp.tallycounter.billing.EntitlementSnapshot
import com.ksp.tallycounter.billing.RestoreResult
import com.ksp.tallycounter.data.backup.BackupManager
import com.ksp.tallycounter.domain.repository.AppPreferences
import com.ksp.tallycounter.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface BackupEvent {
    data class ExportSuccess(val items: Int) : BackupEvent
    data class ImportSuccess(val items: Int) : BackupEvent
    data class Failure(val message: String) : BackupEvent
    data class RestoreSuccess(val isPro: Boolean) : BackupEvent
    data class RestoreFailure(val message: String) : BackupEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: PreferencesRepository,
    private val backup: BackupManager,
    private val billing: BillingManager,
) : ViewModel() {
    val prefs: StateFlow<AppPreferences> =
        preferences.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppPreferences())

    val entitlement: StateFlow<EntitlementSnapshot> =
        billing.entitlement.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EntitlementSnapshot())

    private val _events = MutableSharedFlow<BackupEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<BackupEvent> = _events.asSharedFlow()

    fun toggleHaptics(v: Boolean) { viewModelScope.launch { preferences.setHapticsEnabled(v) } }
    fun setTheme(key: String) { viewModelScope.launch { preferences.setTheme(key) } }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            backup.exportTo(uri)
                .onSuccess { _events.emit(BackupEvent.ExportSuccess(it)) }
                .onFailure { _events.emit(BackupEvent.Failure(it.message ?: "Export failed")) }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            backup.importFrom(uri)
                .onSuccess { _events.emit(BackupEvent.ImportSuccess(it)) }
                .onFailure { _events.emit(BackupEvent.Failure(it.message ?: "Import failed")) }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            when (val r = billing.restore()) {
                is RestoreResult.Success -> _events.emit(BackupEvent.RestoreSuccess(r.isPro))
                is RestoreResult.Error -> _events.emit(BackupEvent.RestoreFailure(r.message))
            }
        }
    }
}
