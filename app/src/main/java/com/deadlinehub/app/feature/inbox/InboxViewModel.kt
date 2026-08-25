package com.deadlinehub.app.feature.inbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.domain.repository.CandidateRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

interface NotificationAccessStateReader {
    fun isGranted(): Boolean
}

sealed interface InboxUiState {
    data object Loading : InboxUiState

    data class Empty(val notificationAccessGranted: Boolean) : InboxUiState

    data class Content(val groups: List<SourceGroup>, val notificationAccessGranted: Boolean) :
        InboxUiState

    data class Error(val notificationAccessGranted: Boolean, val message: String) : InboxUiState
}

class InboxViewModel(
    private val repository: CandidateRepository,
    private val notificationAccessStateReader: NotificationAccessStateReader
) : ViewModel() {
    private val _uiState = MutableStateFlow<InboxUiState>(InboxUiState.Loading)
    val uiState: StateFlow<InboxUiState> = _uiState.asStateFlow()

    private var latestGroups: List<SourceGroup> = emptyList()
    private var accessGranted: Boolean = false

    init {
        refreshNotificationAccess()
        observeGroups()
    }

    fun refreshNotificationAccess() {
        accessGranted = notificationAccessStateReader.isGranted()
        publishState()
    }

    private fun observeGroups() {
        viewModelScope.launch {
            repository
                .getSourceGroups()
                .catch { throwable ->
                    _uiState.value =
                        InboxUiState.Error(
                            notificationAccessGranted = accessGranted,
                            message = throwable.message ?: "Unable to load inbox"
                        )
                }
                .collectLatest { groups ->
                    latestGroups = groups
                    publishState()
                }
        }
    }

    private fun publishState() {
        _uiState.value =
            if (latestGroups.isEmpty()) {
                InboxUiState.Empty(accessGranted)
            } else {
                InboxUiState.Content(latestGroups, accessGranted)
            }
    }
}
