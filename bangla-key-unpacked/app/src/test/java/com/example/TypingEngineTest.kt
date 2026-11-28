package com.example

import android.content.Context
import android.text.InputType
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.test.core.app.ApplicationProvider
import com.example.ime.clipboard.ClipboardRepository
import com.example.ime.emoji.EmojiRepository
import com.example.ime.engine.TextInputProcessor
import com.example.ime.layout.KeyboardLanguage
import com.example.ime.prefs.KeyboardPreferences
import com.example.ime.suggestions.SuggestionEngine
import com.example.ime.theme.KeyboardThemePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TypingEngineTest {

    @Test
    fun banglaUnicodeInsertionAndSmartBackspace() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val editText = EditText(context)
        val editable = android.text.Editable.Factory.getInstance().newEditable("")
        val ic = object : BaseInputConnection(editText, true) {
            override fun getEditable() = editable
        }

        // Type "বাংলা" = ব + া + ং + ল + া
        TextInputProcessor.commitText(ic, "ব")
        TextInputProcessor.commitText(ic, "\u09BE")
        TextInputProcessor.commitText(ic, "\u0982")
        TextInputProcessor.commitText(ic, "ল")
        TextInputProcessor.commitText(ic, "\u09BE")
        assertEquals("বাংলা", editable.toString())

        // Smart backspace removes one Unicode code unit (kar sign) leaving "বাংল"
        TextInputProcessor.performBackspace(ic)
        assertEquals("বাংল", editable.toString())

        // Surrogate-pair emoji deletion removes the full emoji cleanly
        TextInputProcessor.commitText(ic, "😀")
        assertEquals("বাংল😀", editable.toString())
        TextInputProcessor.performBackspace(ic)
        assertEquals("বাংল", editable.toString())
    }

    @Test
    fun passwordFieldDetectionProtectsPrivacy() {
        val passwordInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        val normalInfo = EditorInfo().apply {
            inputType = InputType.TYPE_CLASS_TEXT
        }
        assertTrue(TextInputProcessor.isPasswordField(passwordInfo))
        assertTrue(TextInputProcessor.isNoSuggestionsField(passwordInfo))
        assertFalse(TextInputProcessor.isPasswordField(normalInfo))
    }

    @Test
    fun banglaAndEnglishSuggestionsAndAutocorrectWorkOffline() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val engine = SuggestionEngine(context)

        val defaultBn = engine.suggest("", KeyboardLanguage.BANGLA, true)
        assertEquals(listOf("আমি", "সে", "আপনি"), defaultBn.candidates)

        val prefixBn = engine.suggest("বাং", KeyboardLanguage.BANGLA, true)
        assertTrue(prefixBn.candidates.any { it.startsWith("বাং") })

        val typoEn = engine.suggest("teh", KeyboardLanguage.ENGLISH, true)
        assertEquals("the", typoEn.autocorrectCandidate)
    }

    @Test
    fun emojiSearchSupportsEnglishAndBanglaKeywords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = EmojiRepository(context)

        val bd = repo.search("bangladesh")
        assertTrue(bd.any { it.glyph == "🇧🇩" })

        val smileBn = repo.search("হাসি")
        assertTrue(smileBn.isNotEmpty())
    }

    @Test
    fun clipboardPinDeleteAndClearWork() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clipRepo = ClipboardRepository(context)
        clipRepo.clearUnpinnedOrAll(includePinned = true)

        clipRepo.addEntry("হ্যালো বাংলাদেশ")
        clipRepo.addEntry("Second item")
        val items = clipRepo.getEntries()
        assertEquals(2, items.size)

        val firstId = items.first { it.text == "হ্যালো বাংলাদেশ" }.id
        clipRepo.togglePin(firstId)
        assertTrue(clipRepo.getEntries().first().isPinned)

        clipRepo.clearUnpinnedOrAll(includePinned = false)
        assertEquals(1, clipRepo.getEntries().size)
        clipRepo.clearUnpinnedOrAll(includePinned = true)
        assertTrue(clipRepo.getEntries().isEmpty())
    }

    @Test
    fun preferencesPersistAndResetToDefaults() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = KeyboardPreferences(context)
        prefs.update {
            it.copy(
                themePreset = KeyboardThemePreset.BLACK_GOLD,
                showNumberRow = true,
                fontSizeSp = 25f
            )
        }
        assertEquals(KeyboardThemePreset.BLACK_GOLD, prefs.current().themePreset)
        assertTrue(prefs.current().showNumberRow)
        assertNotNull(prefs.current().toPalette())

        prefs.resetToDefaults()
        assertEquals(KeyboardThemePreset.DARK_GREY, prefs.current().themePreset)
        assertFalse(prefs.current().showNumberRow)
        assertEquals(21f, prefs.current().fontSizeSp, 0.01f)
        prefs.release()
    }
}
