package com.deadlinehub.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun foundationShellLaunches() {
        composeRule.onNodeWithText("DeadlineHub").assertIsDisplayed()
        composeRule.onNodeWithText("Inbox").assertIsDisplayed()
        composeRule.onNodeWithText("No deadline-like messages in the last 72 hours.")
            .assertIsDisplayed()
    }

    @Test
    fun settingsDestinationShowsPermissionAndProductStatus() {
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Notification access").assertIsDisplayed()
        composeRule.onNodeWithText("Supported sources").assertIsDisplayed()
        composeRule.onNodeWithText("Local retention").assertIsDisplayed()
        composeRule.onNodeWithText("Gmail").assertIsDisplayed()
    }
}
