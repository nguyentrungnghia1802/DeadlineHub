package com.deadlinehub.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.data.source.SourceRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SettingsUiState(
    val notificationAccessGranted: Boolean = false,
    val listenerConnected: Boolean = false,
    val supportedSources: List<SourceType> = SourceType.SUPPORTED_IN_DISPLAY_ORDER,
    val gmailConnected: Boolean = false,
    val gmailAccount: String? = null,
    val lastGmailSyncText: String? = null,
    val versionName: String = "0.1.0"
)

class SettingsViewModel(
    private val notificationAccessReader: () -> Boolean,
    private val listenerConnectedReader: () -> Boolean,
    private val versionNameReader: () -> String
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value =
                SettingsUiState(
                    notificationAccessGranted = notificationAccessReader(),
                    listenerConnected = listenerConnectedReader(),
                    supportedSources = SourceType.SUPPORTED_IN_DISPLAY_ORDER
                        .filter { SourceRegistry.getMetadata(it).sourceType.isSupported },
                    versionName = versionNameReader()
                )
        }
    }
}
