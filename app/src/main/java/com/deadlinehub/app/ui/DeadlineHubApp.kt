package com.deadlinehub.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deadlinehub.app.BuildConfig
import com.deadlinehub.app.DeadlineHubApplication
import com.deadlinehub.app.R
import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.data.source.SourceRegistry
import com.deadlinehub.app.data.source.gmail.GmailConnectionStatus
import com.deadlinehub.app.data.source.notification.NotificationAccessHelper
import com.deadlinehub.app.feature.inbox.InboxUiState
import com.deadlinehub.app.feature.inbox.InboxViewModel
import com.deadlinehub.app.feature.inbox.NotificationAccessStateReader
import com.deadlinehub.app.feature.settings.SettingsUiState
import com.deadlinehub.app.feature.settings.SettingsViewModel
import com.deadlinehub.app.ui.theme.DeadlineHubTheme
import com.deadlinehub.app.worker.GmailWorkScheduler
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class TopLevelDestination(val label: String) {
    INBOX("Inbox"),
    SETTINGS("Settings")
}

@Composable
fun DeadlineHubApp() {
    val context = LocalContext.current
    val application = context.applicationContext as DeadlineHubApplication
    val container = application.container
    var destination by rememberSaveable { mutableStateOf(TopLevelDestination.INBOX) }

    val inboxViewModel: InboxViewModel =
        viewModel(
            key = "inbox",
            factory = remember(container) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T = InboxViewModel(
                        repository = container.candidateRepository,
                        notificationAccessStateReader = object : NotificationAccessStateReader {
                            override fun isGranted(): Boolean =
                                NotificationAccessHelper.isNotificationAccessGranted(context)
                        }
                    ) as T
                }
            }
        )
    val settingsViewModel: SettingsViewModel =
        viewModel(
            key = "settings",
            factory = remember(container) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T =
                        SettingsViewModel(
                            notificationAccessReader = {
                                NotificationAccessHelper.isNotificationAccessGranted(context)
                            },
                            listenerConnectedReader = {
                                NotificationAccessHelper.isListenerConnected()
                            },
                            versionNameReader = { BuildConfig.VERSION_NAME },
                            gmailController = container.gmailAccountController
                        ) as T
                }
            }
        )
    val inboxState by inboxViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        inboxViewModel.refreshNotificationAccess()
        settingsViewModel.refresh()
    }

    DeadlineHubTheme {
        Scaffold(
            topBar = {
                Surface(shadowElevation = 2.dp) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                    )
                }
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TopLevelDestination.entries.forEach { item ->
                        TextButton(
                            onClick = { destination = item },
                            modifier = Modifier.semantics {
                                contentDescription = item.label
                            }
                        ) {
                            Text(
                                text = item.label,
                                style = if (destination == item) {
                                    MaterialTheme.typography.labelLarge
                                } else {
                                    MaterialTheme.typography.labelMedium
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            when (destination) {
                TopLevelDestination.INBOX -> InboxScreen(
                    state = inboxState,
                    onOpenNotificationSettings = {
                        context.startActivity(NotificationAccessHelper.getSettingsIntent(context))
                    },
                    modifier = Modifier.padding(innerPadding)
                )

                TopLevelDestination.SETTINGS -> SettingsScreen(
                    state = settingsState,
                    onOpenNotificationSettings = {
                        context.startActivity(NotificationAccessHelper.getSettingsIntent(context))
                    },
                    onConnectGmail = settingsViewModel::connectGmail,
                    onDisconnectGmail = settingsViewModel::disconnectGmail,
                    onSyncGmail = {
                        container.gmailAccountController.markSyncQueued()
                        GmailWorkScheduler.enqueueManual(context)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun InboxScreen(
    state: InboxUiState,
    onOpenNotificationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (state) {
            InboxUiState.Loading -> item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is InboxUiState.Empty -> {
                if (!state.notificationAccessGranted) {
                    item { NotificationAccessBanner(onOpenNotificationSettings) }
                }
                item { EmptyInboxState() }
            }

            is InboxUiState.Content -> {
                if (!state.notificationAccessGranted) {
                    item { NotificationAccessBanner(onOpenNotificationSettings) }
                }
                items(state.groups, key = { it.sourceType.name }) { group ->
                    SourceGroupSection(group)
                }
            }

            is InboxUiState.Error -> item {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun NotificationAccessBanner(onOpenSettings: () -> Unit) {
    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Notification access is off",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text =
                    "DeadlineHub reads only supported app notifications while access is granted. " +
                        "Notification text can be incomplete."
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onOpenSettings) {
                Text("Open notification settings")
            }
        }
    }
}

@Composable
private fun EmptyInboxState() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 72.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No deadline-like messages in the last 72 hours.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("DeadlineHub will collect new messages from enabled sources.")
    }
}

@Composable
internal fun SourceGroupSection(group: SourceGroup) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SourceGroupHeader(group)
        group.messages.forEach { candidate ->
            key(candidate.contentHash) {
                CandidateMessageCard(candidate)
            }
        }
    }
}

@Composable
internal fun SourceGroupHeader(group: SourceGroup) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SourceIcon(group.sourceType)
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = SourceRegistry.getMetadata(group.sourceType).displayName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "Updated ${formatInstant(group.lastContentUpdateAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SourceIcon(sourceType: SourceType) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.primary)
            .semantics {
                contentDescription = "${sourceType.displayName} icon"
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = sourceType.displayName.take(1),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
internal fun CandidateMessageCard(candidate: CandidateMessage) {
    var expanded by rememberSaveable(candidate.contentHash) { mutableStateOf(false) }
    var hasOverflow by remember(candidate.contentHash) { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = candidate.sender?.takeIf { it.isNotBlank() } ?: "Unknown sender",
                style = MaterialTheme.typography.titleSmall
            )
            candidate.conversation?.takeIf { it.isNotBlank() }?.let { conversation ->
                Text(
                    text = conversation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formatInstant(candidate.contentTimestamp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = candidate.rawText,
                maxLines = if (expanded) Int.MAX_VALUE else 4,
                overflow = if (expanded) TextOverflow.Visible else TextOverflow.Ellipsis,
                onTextLayout = { result ->
                    if (!expanded) hasOverflow = result.hasVisualOverflow
                }
            )
            if (hasOverflow || expanded) {
                TextButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.semantics {
                        contentDescription = if (expanded) "Collapse message" else "Expand message"
                    }
                ) {
                    Text(if (expanded) "Show less" else "View more")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    state: SettingsUiState,
    onOpenNotificationSettings: () -> Unit,
    onConnectGmail: () -> Unit,
    onDisconnectGmail: () -> Unit,
    onSyncGmail: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsAccessCard(state, onOpenNotificationSettings)
        }
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Supported sources", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    state.supportedSources.forEach { source ->
                        Text(
                            text = "• ${SourceRegistry.getMetadata(source).displayName}",
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Local retention", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Captured candidate content is kept locally for at most 72 hours.")
                }
            }
        }
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Gmail", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (state.gmailConnected) {
                            "Connected as ${state.gmailAccount}"
                        } else {
                            when (state.gmailStatus) {
                                GmailConnectionStatus.AUTHENTICATION_REQUIRED ->
                                    state.gmailError ?: "Authentication required"

                                GmailConnectionStatus.ERROR ->
                                    state.gmailError ?: "Gmail unavailable"

                                else -> "Not connected"
                            }
                        }
                    )
                    Text("Read-only Gmail integration is available when configured.")
                    state.lastGmailSyncText?.let { lastSync ->
                        Text("Last successful sync: $lastSync")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    when (state.gmailStatus) {
                        GmailConnectionStatus.CONNECTED,
                        GmailConnectionStatus.SYNCING -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onSyncGmail) {
                                    Text(
                                        if (state.gmailStatus ==
                                            GmailConnectionStatus.SYNCING
                                        ) {
                                            "Sync queued"
                                        } else {
                                            "Sync now"
                                        }
                                    )
                                }
                                TextButton(onClick = onDisconnectGmail) { Text("Disconnect") }
                            }
                        }

                        else -> Button(onClick = onConnectGmail) { Text("Connect Gmail") }
                    }
                }
            }
        }
        item {
            HorizontalDivider()
            Text(
                text = "Version ${state.versionName}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun SettingsAccessCard(state: SettingsUiState, onOpenNotificationSettings: () -> Unit) {
    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Notification access", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(if (state.notificationAccessGranted) "Granted" else "Not granted")
            Text(
                if (state.listenerConnected) {
                    "Listener connected"
                } else {
                    "Listener waiting for Android"
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onOpenNotificationSettings) {
                Text("Open notification settings")
            }
        }
    }
}

private fun formatInstant(instant: Instant): String =
    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.getDefault())
        .withZone(ZoneId.systemDefault())
        .format(instant)
