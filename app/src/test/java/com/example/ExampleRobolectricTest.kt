package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches ZX GLORY OB56`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("ZX GLORY OB56", context.getString(R.string.app_name))
    }

    @Test
    fun `console controls validation overlay and navigation work end to end`() {
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(1_600L)
        composeRule.waitForIdle()
        if (composeRule.onAllNodesWithTag("skip_splash_button").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithTag("skip_splash_button").performClick()
            composeRule.waitForIdle()
        }

        // Verify main screen elements
        composeRule.onNodeWithTag("connection_status_pill").assertIsDisplayed()
        composeRule.onNodeWithTag("country_bd_chip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("country_ind_chip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("bd_direct_badge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("overlay_switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("guild_id_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("send_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("restart_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("clear_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("logs_window").performScrollTo().assertIsDisplayed()

        // Switch country to IND and verify BD DIRECT shifts to STANDBY
        composeRule.onNodeWithTag("country_ind_chip").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bd_direct_badge").performScrollTo()
        composeRule.onNodeWithText("BD DIRECT: STANDBY").assertIsDisplayed()

        // Switch back to BD
        composeRule.onNodeWithTag("country_bd_chip").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bd_direct_badge").performScrollTo()
        composeRule.onNodeWithText("BD DIRECT: ON").assertIsDisplayed()

        // Toggle OVERLAY HUD on and verify floating panel appears
        composeRule.onNodeWithTag("overlay_switch").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("hud_overlay_panel").assertIsDisplayed()

        // Invalid short Guild ID triggers validation error banner
        composeRule.onNodeWithTag("guild_id_input").performScrollTo().performTextInput("1234")
        composeRule.onNodeWithTag("send_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("error_banner").performScrollTo().assertIsDisplayed()

        // Clear resets input and clears error banner
        composeRule.onNodeWithTag("clear_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Navigate through History, Settings, About tabs
        composeRule.onNodeWithTag("nav_history").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("NO HISTORY RECORDS").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_base_url_input").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_about").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BUILD v1.0.0-OB56 • NATIVE KOTLIN").assertIsDisplayed()
    }
}
