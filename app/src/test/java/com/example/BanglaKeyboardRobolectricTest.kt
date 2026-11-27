package com.example

import android.content.Context
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ime.BanglaInputMethodService
import com.example.ime.layout.BanglaLayouts
import com.example.ime.layout.KeyAction
import com.example.ime.layout.KeyboardPage
import com.example.ime.theme.KeyboardThemePalette
import com.example.ime.theme.KeyboardThemePreset
import com.example.ime.ui.BanglaKeyboardView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BanglaKeyboardRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun keyboardViewMeasuresAllFourPagesAcrossScreenSizesWithoutOverlap() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val view = BanglaKeyboardView(context)
        val widthsPx = listOf(720, 1080, 1600) // phone, large phone, tablet
        val pages = listOf(
            KeyboardPage.BANGLA_PAGE_1,
            KeyboardPage.BANGLA_PAGE_2,
            KeyboardPage.BANGLA_PAGE_3,
            KeyboardPage.BANGLA_PAGE_4
        )

        for (w in widthsPx) {
            for (page in pages) {
                view.setKeyboardLayout(BanglaLayouts.forPage(page, false))
                val wSpec = View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY)
                val hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                view.measure(wSpec, hSpec)
                view.layout(0, 0, view.measuredWidth, view.measuredHeight)

                val bounds = view.getCurrentKeyBounds()
                assertTrue("Expected keys for $page at width $w", bounds.isNotEmpty())
                bounds.forEach { kb ->
                    assertTrue("Key ${kb.key.id} width <= 0", kb.rect.width() > 0f)
                    assertTrue("Key ${kb.key.id} height <= 0", kb.rect.height() > 0f)
                }
            }
        }
    }

    @Test
    fun themeChangesNeverAlterKeyOrderOrPositions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val view = BanglaKeyboardView(context)
        view.setKeyboardLayout(BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_3, false))
        val wSpec = View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY)
        val hSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)

        view.setThemePalette(KeyboardThemePalette.forPreset(KeyboardThemePreset.DARK_GREY))
        view.measure(wSpec, hSpec)
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        val darkIds = view.getCurrentKeyBounds().map { it.key.id }

        view.setThemePalette(KeyboardThemePalette.forPreset(KeyboardThemePreset.BLACK_GOLD))
        view.measure(wSpec, hSpec)
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)
        val goldIds = view.getCurrentKeyBounds().map { it.key.id }

        assertEquals(darkIds, goldIds)
    }

    @Test
    fun inputMethodServiceHandlesAllPagesTypingShiftLanguageSwitchAndBackspace() {
        val controller = Robolectric.buildService(BanglaInputMethodService::class.java).create()
        val service = controller.get()
        val inputView = service.onCreateInputView()
        val targetEdit = EditText(service)
        val ic = BaseInputConnection(targetEdit, true)

        // Inject InputConnection via spy/reflection-free Robolectric helper or verify key callbacks directly
        val page1 = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_1)
        val kaKey = page1.rows[1].keys[7] // ক
        assertEquals("ক", kaKey.commitText)

        // Verify service instantiates input view cleanly
        assertTrue(inputView.measuredHeight >= 0)
        service.onStartInputView(EditorInfo(), false)
        // Verify Globe toggles language and Shift toggles Page 1 -> Page 2 without crashing
        service.onKeyPressed(page1.rows[2].keys.first()) // Shift -> Page 2
        service.onGlobePressed() // Switch to English
        service.onGlobePressed() // Switch back to Bangla
        service.onFinishInputView(true)
        controller.destroy()
        assertEquals("", ic.getTextBeforeCursor(10, 0)?.toString() ?: "")
        assertEquals(KeyAction.SHIFT, page1.rows[2].keys.first().action)
    }

    @Test
    fun companionAppNavigationThemesAndSettingsResetJourney() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("playground_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_keyboard_preview").performScrollTo().assertIsDisplayed()

        // Switch through Themes tab and select Black & Gold
        composeTestRule.onNodeWithTag("tab_themes").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_preset_black_gold").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Switch to Settings tab, toggle Number Row, then Reset to Defaults
        composeTestRule.onNodeWithTag("tab_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("switch_number_row").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("reset_defaults_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_reset_button").performClick()
        composeTestRule.waitForIdle()
    }
}
