package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w840dp-h1024dp-mdpi")
class QuickPayTabletUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun wideTabletScreen_showsNavigationRailInsteadOfBottomBar() {
        composeRule.waitUntil(timeoutMillis = 6_000L) {
            composeRule.onAllNodesWithTag("onboarding_skip_btn").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("demo_login_btn").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("adaptive_nav_rail").fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithTag("onboarding_skip_btn").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_skip_btn").performClick()
            composeRule.waitForIdle()
        }
        if (composeRule.onAllNodesWithTag("adaptive_nav_rail").fetchSemanticsNodes().isEmpty()) {
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodesWithTag("demo_login_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("demo_login_btn").performScrollTo().performClick()
            composeRule.waitForIdle()
        }

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("adaptive_nav_rail").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("adaptive_nav_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_home").assertIsDisplayed()
        composeRule.onNodeWithTag("tab_cart").assertIsDisplayed()
    }
}
