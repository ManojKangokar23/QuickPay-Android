package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class QuickPayUiRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun fullDemoJourney_onboardingLoginHomeKannadaAndThemeSwitch_workSmoothly() {
        // Wait for Splash delay + DB seed to reach Onboarding, Login, or Home (order-independent across tests)
        composeRule.waitUntil(timeoutMillis = 6_000L) {
            composeRule.onAllNodesWithTag("onboarding_skip_btn").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("demo_login_btn").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithTag("hero_start_shopping_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        if (composeRule.onAllNodesWithTag("onboarding_skip_btn").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("onboarding_skip_btn").performClick()
            composeRule.waitForIdle()
        }

        if (composeRule.onAllNodesWithTag("hero_start_shopping_btn").fetchSemanticsNodes().isEmpty()) {
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodesWithTag("demo_login_btn").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("demo_login_btn").performScrollTo().performClick()
            composeRule.waitForIdle()
        }

        // Home Dashboard should appear
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("hero_start_shopping_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("hero_start_shopping_btn").assertIsDisplayed()

        // Navigate to Profile & switch language to Kannada + theme to Dark
        composeRule.onNodeWithTag("tab_profile").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("lang_chip_KANNADA").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ಪ್ರೊಫೈಲ್ ಮತ್ತು ಸೆಟ್ಟಿಂಗ್‌ಗಳು").assertIsDisplayed()

        composeRule.onNodeWithTag("theme_chip_DARK").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Switch back to English and open Scan & Shop
        composeRule.onNodeWithTag("lang_chip_ENGLISH").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_scan").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_barcode_input").performScrollTo().assertIsDisplayed()

        // Open Demo Barcodes screen, display large barcode for Amul Taaza Toned Milk, and test in scanner
        composeRule.onNodeWithTag("open_demo_barcodes_btn").performScrollTo().performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithTag("display_barcode_p_amul_milk").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("display_barcode_p_amul_milk").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("large_barcode_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("dialog_test_in_scanner_btn").performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithTag("scanned_product_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("scanned_product_card").assertIsDisplayed()
        composeRule.onNodeWithText("Amul Taaza Toned Milk").assertIsDisplayed()
        composeRule.onNodeWithTag("scanner_budget_tracker").assertIsDisplayed()

        // Add scanned product to cart, verify it appears, remove and Undo
        composeRule.onNodeWithTag("scanner_add_to_cart_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_cart").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithTag("remove_cart_item_p_amul_milk").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("remove_cart_item_p_amul_milk").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithTag("remove_cart_item_p_amul_milk").fetchSemanticsNodes().isEmpty()
        }
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithTag("snackbar_undo_btn").fetchSemanticsNodes().isNotEmpty() ||
                runCatching { composeRule.onNodeWithText("Undo").assertIsDisplayed(); true }.getOrDefault(false)
        }
        composeRule.onNodeWithText("Undo").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodesWithTag("remove_cart_item_p_amul_milk").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Amul Taaza Toned Milk").assertIsDisplayed()

        // Navigate back to Home -> Shopping List
        composeRule.onNodeWithTag("tab_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_shopping_list_card").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("shopping_list_add_btn").assertIsDisplayed()
    }
}
