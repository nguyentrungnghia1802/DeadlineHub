package com.deadlinehub.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deadlinehub.app.core.model.CandidateMessage
import com.deadlinehub.app.core.model.SourceGroup
import com.deadlinehub.app.core.model.SourceType
import com.deadlinehub.app.ui.theme.DeadlineHubTheme
import java.time.Instant
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CandidateMessageCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun shortMessageDoesNotShowExpansionControl() {
        composeRule.setContent {
            DeadlineHubTheme {
                CandidateMessageCard(candidate("Short deadline message"))
            }
        }

        composeRule.onNodeWithText("Short deadline message").assertIsDisplayed()
        composeRule.onAllNodesWithText("View more").assertCountEquals(0)
    }

    @Test
    fun longMessageExpandsAndCollapsesWithoutMutation() {
        val body = (1..12).joinToString("\n") { "Line $it: submit before Friday 13:00" }
        composeRule.setContent {
            MaterialTheme {
                CandidateMessageCard(candidate(body))
            }
        }

        composeRule.onNodeWithContentDescription("Expand message").assertIsDisplayed()
        composeRule.onNodeWithText("View more").performClick()
        composeRule.onNodeWithContentDescription("Collapse message").assertIsDisplayed()
        composeRule.onNodeWithText("Show less").assertIsDisplayed()
        composeRule.onAllNodesWithText("Line 12: submit before Friday 13:00", substring = true)
            .assertCountEquals(1)

        composeRule.onNodeWithText("Show less").performClick()
        composeRule.onNodeWithText("View more").assertIsDisplayed()
    }

    @Test
    fun longMessageControlRemainsAccessibleAtLargeFontScale() {
        composeRule.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density = density.density, fontScale = 1.5f)
            ) {
                DeadlineHubTheme {
                    CandidateMessageCard(candidate((1..12).joinToString("\n") { "Line $it" }))
                }
            }
        }

        composeRule.onNodeWithContentDescription("Expand message").assertIsDisplayed()
        composeRule.onNodeWithText("View more").assertIsDisplayed()
    }

    @Test
    fun largeCandidateSetRendersWithStableMessageIdentity() {
        val messages = (1..120).map { index ->
            candidate(
                text = "Deadline item #$index: submit before Friday 13:00",
                contentHash = "large-$index"
            )
        }
        composeRule.setContent {
            DeadlineHubTheme {
                androidx.compose.foundation.lazy.LazyColumn {
                    item {
                        SourceGroupSection(
                            SourceGroup(
                                sourceType = SourceType.SLACK,
                                lastContentUpdateAt = messages.first().contentTimestamp,
                                messages = messages
                            )
                        )
                    }
                }
            }
        }

        composeRule.onAllNodesWithText("Deadline item #120", substring = true).assertCountEquals(1)
    }

    @Test
    fun sourceHeaderShowsLocalizedContentTimestamp() {
        val timestamp = Instant.parse("2026-08-26T10:00:00Z")
        composeRule.setContent {
            DeadlineHubTheme {
                SourceGroupHeader(
                    SourceGroup(
                        sourceType = SourceType.ZALO,
                        lastContentUpdateAt = timestamp,
                        messages = listOf(candidate("Submit before Friday 13:00"))
                    )
                )
            }
        }

        composeRule.onNodeWithText("Zalo").assertIsDisplayed()
        composeRule.onNodeWithText("Updated", substring = true).assertIsDisplayed()
    }

    private fun candidate(text: String, contentHash: String? = null): CandidateMessage {
        val capturedAt = Instant.parse("2026-08-26T10:00:00Z")
        return CandidateMessage(
            sourceType = SourceType.ZALO,
            sender = "Test sender",
            capturedAt = capturedAt,
            rawText = text,
            contentHash = contentHash ?: "test-${text.hashCode()}",
            deadlineScore = 80,
            detectorVersion = "test",
            expiresAt = capturedAt.plusSeconds(72 * 60 * 60)
        )
    }
}
