package com.example.ui

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import com.example.ime.BanglaInputMethodService
import com.example.ime.clipboard.ClipboardRepository
import com.example.ime.layout.KeyboardLanguage
import com.example.ime.layout.KeyboardPage
import com.example.ime.prefs.KeyboardPreferences
import com.example.ime.prefs.KeyboardSettings
import com.example.ime.suggestions.SuggestionEngine
import com.example.ime.theme.KeyboardThemePreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ImeStatus(
    val isEnabledInSystem: Boolean = false,
    val isSelectedAsDefault: Boolean = false,
    val hasMicPermission: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    val preferences = KeyboardPreferences(application)
    private val clipboardRepository = ClipboardRepository(application)
    private val suggestionEngine = SuggestionEngine(application)

    val settings: StateFlow<KeyboardSettings> = preferences.settings

    private val _imeStatus = MutableStateFlow(ImeStatus())
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    private val _previewPage = MutableStateFlow(KeyboardPage.BANGLA_PAGE_1)
    val previewPage: StateFlow<KeyboardPage> = _previewPage.asStateFlow()

    private val _playgroundText = MutableStateFlow("আমি বাংলায় গান গাই।")
    val playgroundText: StateFlow<String> = _playgroundText.asStateFlow()

    init {
        refreshSystemStatus()
    }

    fun refreshSystemStatus() {
        val ctx = getApplication<Application>()
        val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val expectedComponent = ComponentName(ctx, BanglaInputMethodService::class.java)

        val enabled = imm?.enabledInputMethodList?.any {
            it.component == expectedComponent || it.packageName == ctx.packageName
        } ?: false

        val defaultId = try {
            Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        } catch (_: Exception) {
            ""
        }
        val selected = defaultId == expectedComponent.flattenToShortString() ||
            defaultId == expectedComponent.flattenToString()

        val micGranted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        _imeStatus.value = ImeStatus(
            isEnabledInSystem = enabled,
            isSelectedAsDefault = selected,
            hasMicPermission = micGranted
        )
    }

    fun setPreviewPage(page: KeyboardPage) {
        _previewPage.value = page
    }

    fun updatePlaygroundText(text: String) {
        _playgroundText.value = text
    }

    fun appendToPlayground(text: String) {
        _playgroundText.value += text
    }

    fun backspacePlayground() {
        val cur = _playgroundText.value
        if (cur.isEmpty()) return
        val cp = Character.codePointBefore(cur, cur.length)
        val count = Character.charCount(cp)
        _playgroundText.value = cur.dropLast(count)
    }

    fun setThemePreset(preset: KeyboardThemePreset) {
        preferences.update {
            it.copy(
                themePreset = preset,
                customBgColor = null,
                customKeyColor = null,
                customTextColor = null
            )
        }
    }

    fun setCustomBgColor(color: Int?) = preferences.update { it.copy(customBgColor = color) }
    fun setCustomKeyColor(color: Int?) = preferences.update { it.copy(customKeyColor = color) }
    fun setCustomTextColor(color: Int?) = preferences.update { it.copy(customTextColor = color) }
    fun setCornerRadius(dp: Float) = preferences.update { it.copy(cornerRadiusDp = dp) }
    fun setKeySpacing(dp: Float) = preferences.update { it.copy(keySpacingDp = dp) }
    fun setFontSize(sp: Float) = preferences.update { it.copy(fontSizeSp = sp) }
    fun setHeightMultiplier(mult: Float) = preferences.update { it.copy(heightMultiplier = mult) }

    fun setVibrationEnabled(enabled: Boolean) = preferences.update { it.copy(vibrationEnabled = enabled) }
    fun setVibrationDuration(ms: Int) = preferences.update { it.copy(vibrationDurationMs = ms) }
    fun setSoundEnabled(enabled: Boolean) = preferences.update { it.copy(soundEnabled = enabled) }
    fun setSoundVolume(vol: Float) = preferences.update { it.copy(soundVolume = vol) }

    fun setShowNumberRow(show: Boolean) = preferences.update { it.copy(showNumberRow = show) }
    fun setShowSuggestions(show: Boolean) = preferences.update { it.copy(showSuggestions = show) }
    fun setAutocorrectEnabled(enabled: Boolean) = preferences.update { it.copy(autocorrectEnabled = enabled) }
    fun setAutoCapitalizeEnglish(enabled: Boolean) = preferences.update { it.copy(autoCapitalizeEnglish = enabled) }
    fun setClipboardHistoryEnabled(enabled: Boolean) = preferences.update { it.copy(clipboardHistoryEnabled = enabled) }

    fun setDefaultLanguage(lang: KeyboardLanguage) = preferences.update { it.copy(defaultLanguage = lang) }
    fun setBanglaEnabled(enabled: Boolean) = preferences.update {
        val nextBangla = enabled || !it.englishEnabled
        val nextDefault = if (!nextBangla) KeyboardLanguage.ENGLISH else it.defaultLanguage
        it.copy(banglaEnabled = nextBangla, defaultLanguage = nextDefault)
    }

    fun setEnglishEnabled(enabled: Boolean) = preferences.update {
        val nextEnglish = enabled || !it.banglaEnabled
        val nextDefault = if (!nextEnglish) KeyboardLanguage.BANGLA else it.defaultLanguage
        it.copy(englishEnabled = nextEnglish, defaultLanguage = nextDefault)
    }

    fun clearClipboardHistory() {
        clipboardRepository.clearUnpinnedOrAll(includePinned = true)
    }

    fun clearLearnedWords() {
        suggestionEngine.clearLearnedWords()
    }

    fun resetAllSettings() {
        preferences.resetToDefaults()
    }

    override fun onCleared() {
        super.onCleared()
        preferences.release()
    }
}
