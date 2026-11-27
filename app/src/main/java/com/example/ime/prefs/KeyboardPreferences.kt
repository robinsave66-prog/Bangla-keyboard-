package com.example.ime.prefs

import android.content.Context
import android.content.SharedPreferences
import com.example.ime.layout.KeyboardLanguage
import com.example.ime.theme.KeyboardThemePalette
import com.example.ime.theme.KeyboardThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class KeyboardSettings(
    val themePreset: KeyboardThemePreset = KeyboardThemePreset.DARK_GREY,
    val customBgColor: Int? = null,
    val customKeyColor: Int? = null,
    val customTextColor: Int? = null,
    val cornerRadiusDp: Float = 8f,
    val keySpacingDp: Float = 5f,
    val fontSizeSp: Float = 21f,
    val heightMultiplier: Float = 1.0f,
    val vibrationEnabled: Boolean = true,
    val vibrationDurationMs: Int = 18,
    val soundEnabled: Boolean = false,
    val soundVolume: Float = 0.5f,
    val showNumberRow: Boolean = false,
    val showSuggestions: Boolean = true,
    val autocorrectEnabled: Boolean = true,
    val autoCapitalizeEnglish: Boolean = true,
    val clipboardHistoryEnabled: Boolean = true,
    val defaultLanguage: KeyboardLanguage = KeyboardLanguage.BANGLA,
    val banglaEnabled: Boolean = true,
    val englishEnabled: Boolean = true
) {
    fun toPalette(): KeyboardThemePalette = KeyboardThemePalette.forPreset(
        preset = themePreset,
        customBgColor = customBgColor,
        customKeyColor = customKeyColor,
        customTextColor = customTextColor,
        cornerRadiusDp = cornerRadiusDp,
        keySpacingDp = keySpacingDp,
        fontSizeSp = fontSizeSp,
        heightMultiplier = heightMultiplier
    )
}

class KeyboardPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readFromPrefs())
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readFromPrefs()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    fun current(): KeyboardSettings = readFromPrefs()

    fun update(transform: (KeyboardSettings) -> KeyboardSettings) {
        val next = transform(readFromPrefs())
        writeToPrefs(next)
        _settings.value = next
    }

    fun resetToDefaults() {
        val defaults = KeyboardSettings()
        prefs.edit().clear().apply()
        writeToPrefs(defaults)
        _settings.value = defaults
    }

    private fun readFromPrefs(): KeyboardSettings {
        val presetId = prefs.getString(KEY_THEME_PRESET, KeyboardThemePreset.DARK_GREY.id)
        val preset = KeyboardThemePreset.entries.find { it.id == presetId } ?: KeyboardThemePreset.DARK_GREY
        val langCode = prefs.getString(KEY_DEFAULT_LANG, KeyboardLanguage.BANGLA.code)
        val defaultLang = KeyboardLanguage.entries.find { it.code == langCode } ?: KeyboardLanguage.BANGLA

        val banglaOn = prefs.getBoolean(KEY_BANGLA_ENABLED, true)
        val englishOn = prefs.getBoolean(KEY_ENGLISH_ENABLED, true)

        return KeyboardSettings(
            themePreset = preset,
            customBgColor = if (prefs.contains(KEY_CUSTOM_BG)) prefs.getInt(KEY_CUSTOM_BG, 0) else null,
            customKeyColor = if (prefs.contains(KEY_CUSTOM_KEY)) prefs.getInt(KEY_CUSTOM_KEY, 0) else null,
            customTextColor = if (prefs.contains(KEY_CUSTOM_TEXT)) prefs.getInt(KEY_CUSTOM_TEXT, 0) else null,
            cornerRadiusDp = prefs.getFloat(KEY_CORNER_RADIUS, 8f).coerceIn(2f, 18f),
            keySpacingDp = prefs.getFloat(KEY_SPACING, 5f).coerceIn(2f, 10f),
            fontSizeSp = prefs.getFloat(KEY_FONT_SIZE, 21f).coerceIn(15f, 28f),
            heightMultiplier = prefs.getFloat(KEY_HEIGHT_MULT, 1.0f).coerceIn(0.80f, 1.25f),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
            vibrationDurationMs = prefs.getInt(KEY_VIBRATION_MS, 18).coerceIn(5, 50),
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, false),
            soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.5f).coerceIn(0.1f, 1.0f),
            showNumberRow = prefs.getBoolean(KEY_SHOW_NUMBER_ROW, false),
            showSuggestions = prefs.getBoolean(KEY_SHOW_SUGGESTIONS, true),
            autocorrectEnabled = prefs.getBoolean(KEY_AUTOCORRECT, true),
            autoCapitalizeEnglish = prefs.getBoolean(KEY_AUTO_CAPS, true),
            clipboardHistoryEnabled = prefs.getBoolean(KEY_CLIPBOARD_ENABLED, true),
            defaultLanguage = defaultLang,
            banglaEnabled = banglaOn || !englishOn,
            englishEnabled = englishOn
        )
    }

    private fun writeToPrefs(s: KeyboardSettings) {
        prefs.edit().apply {
            putString(KEY_THEME_PRESET, s.themePreset.id)
            if (s.customBgColor != null) putInt(KEY_CUSTOM_BG, s.customBgColor) else remove(KEY_CUSTOM_BG)
            if (s.customKeyColor != null) putInt(KEY_CUSTOM_KEY, s.customKeyColor) else remove(KEY_CUSTOM_KEY)
            if (s.customTextColor != null) putInt(KEY_CUSTOM_TEXT, s.customTextColor) else remove(KEY_CUSTOM_TEXT)
            putFloat(KEY_CORNER_RADIUS, s.cornerRadiusDp)
            putFloat(KEY_SPACING, s.keySpacingDp)
            putFloat(KEY_FONT_SIZE, s.fontSizeSp)
            putFloat(KEY_HEIGHT_MULT, s.heightMultiplier)
            putBoolean(KEY_VIBRATION_ENABLED, s.vibrationEnabled)
            putInt(KEY_VIBRATION_MS, s.vibrationDurationMs)
            putBoolean(KEY_SOUND_ENABLED, s.soundEnabled)
            putFloat(KEY_SOUND_VOLUME, s.soundVolume)
            putBoolean(KEY_SHOW_NUMBER_ROW, s.showNumberRow)
            putBoolean(KEY_SHOW_SUGGESTIONS, s.showSuggestions)
            putBoolean(KEY_AUTOCORRECT, s.autocorrectEnabled)
            putBoolean(KEY_AUTO_CAPS, s.autoCapitalizeEnglish)
            putBoolean(KEY_CLIPBOARD_ENABLED, s.clipboardHistoryEnabled)
            putString(KEY_DEFAULT_LANG, s.defaultLanguage.code)
            putBoolean(KEY_BANGLA_ENABLED, s.banglaEnabled)
            putBoolean(KEY_ENGLISH_ENABLED, s.englishEnabled)
            apply()
        }
    }

    fun release() {
        prefs.unregisterOnSharedPreferenceChangeListener(listener)
    }

    companion object {
        private const val PREFS_NAME = "bangla_keyboard_prefs"
        private const val KEY_THEME_PRESET = "theme_preset"
        private const val KEY_CUSTOM_BG = "custom_bg_color"
        private const val KEY_CUSTOM_KEY = "custom_key_color"
        private const val KEY_CUSTOM_TEXT = "custom_text_color"
        private const val KEY_CORNER_RADIUS = "corner_radius_dp"
        private const val KEY_SPACING = "key_spacing_dp"
        private const val KEY_FONT_SIZE = "font_size_sp"
        private const val KEY_HEIGHT_MULT = "height_multiplier"
        private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        private const val KEY_VIBRATION_MS = "vibration_ms"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_SOUND_VOLUME = "sound_volume"
        private const val KEY_SHOW_NUMBER_ROW = "show_number_row"
        private const val KEY_SHOW_SUGGESTIONS = "show_suggestions"
        private const val KEY_AUTOCORRECT = "autocorrect_enabled"
        private const val KEY_AUTO_CAPS = "auto_capitalize_english"
        private const val KEY_CLIPBOARD_ENABLED = "clipboard_history_enabled"
        private const val KEY_DEFAULT_LANG = "default_language"
        private const val KEY_BANGLA_ENABLED = "bangla_enabled"
        private const val KEY_ENGLISH_ENABLED = "english_enabled"
    }
}
