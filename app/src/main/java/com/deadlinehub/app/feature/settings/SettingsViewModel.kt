package com.deadlinehub.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.data.source.SourceRegistry
import com.deadlinehub.app.data.source.gmail.GmailAccountController
import com.deadlinehub.app.data.source.gmail.GmailConnectionState
import com.deadlinehub.app.data.source.gmail.GmailConnectionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class SettingsUiState(
    val notificationAccessGranted: Boolean = false,
    val listenerConnected: Boolean = false,
    val supportedSources: List<SourceType> = SourceType.SUPPORTED_IN_DISPLAY_ORDER,
    val gmailConnected: Boolean = false,
    val gmailAccount: String? = null,
    val lastGmailSyncText: String? = null,
    val gmailStatus: GmailConnectionStatus = GmailConnectionStatus.DISCONNECTED,
    val gmailError: String? = null,
    val versionName: String = "0.1.0"
)

class SettingsViewModel(
    private val notificationAccessReader: () -> Boolean,
    private val listenerConnectedReader: () -> Boolean,
    private val versionNameReader: () -> String,
    private val gmailController: GmailAccountController? = null
) : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        refresh()
        observeGmail()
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
            gmailController?.refresh()
        }
    }

    fun connectGmail() {
        viewModelScope.launch { gmailController?.connect() }
    }

    fun disconnectGmail() {
        viewModelScope.launch { gmailController?.disconnect() }
    }

    private fun observeGmail() {
        val controller = gmailController ?: return
        viewModelScope.launch {
            controller.state.collect { state ->
                _uiState.value = _uiState.value.withGmail(state)
            }
        }
    }

    private fun SettingsUiState.withGmail(state: GmailConnectionState): SettingsUiState = copy(
        gmailConnected =
            state.status == GmailConnectionStatus.CONNECTED ||
                state.status == GmailConnectionStatus.SYNCING,
        gmailAccount = state.accountEmail,
        lastGmailSyncText = state.lastSuccessfulSyncAt?.toString(),
        gmailStatus = state.status,
        gmailError = state.errorMessage
    )
}
