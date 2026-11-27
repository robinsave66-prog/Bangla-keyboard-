package com.example.ime

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import com.example.MainActivity
import com.example.ime.clipboard.ClipboardRepository
import com.example.ime.emoji.EmojiRepository
import com.example.ime.engine.TextInputProcessor
import com.example.ime.layout.AlternateKey
import com.example.ime.layout.BanglaLayouts
import com.example.ime.layout.EnglishLayouts
import com.example.ime.layout.KeyAction
import com.example.ime.layout.KeySpec
import com.example.ime.layout.KeyboardLanguage
import com.example.ime.layout.KeyboardPage
import com.example.ime.prefs.KeyboardPreferences
import com.example.ime.prefs.KeyboardSettings
import com.example.ime.suggestions.SuggestionEngine
import com.example.ime.ui.BanglaKeyboardView
import com.example.ime.ui.KeyboardContainerView
import com.example.ime.ui.KeyboardFeedbackManager
import com.example.ime.voice.VoiceInputController
import com.example.ime.voice.VoicePermissionActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Genuine Android system InputMethodService (IME) for Bangla Keyboard.
 * Works across all standard Android apps (WhatsApp, Chrome, SMS, Gmail, Messenger, etc.).
 */
class BanglaInputMethodService : InputMethodService(), BanglaKeyboardView.Listener {

    private lateinit var preferences: KeyboardPreferences
    private lateinit var suggestionEngine: SuggestionEngine
    private lateinit var emojiRepository: EmojiRepository
    private lateinit var clipboardRepository: ClipboardRepository
    private lateinit var feedbackManager: KeyboardFeedbackManager
    private lateinit var voiceController: VoiceInputController

    private var containerView: KeyboardContainerView? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var currentLanguage = KeyboardLanguage.BANGLA
    private var currentPage = KeyboardPage.BANGLA_PAGE_1
    private var isBanglaShiftLocked = false
    private var activeEditorInfo: EditorInfo? = null
    private var currentAutocorrectCandidate: String? = null

    private val voiceResultReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val result = intent?.getStringExtra(VoicePermissionActivity.EXTRA_RESULT_TEXT) ?: return
            if (result.isNotBlank()) {
                TextInputProcessor.commitText(currentInputConnection, "$result ")
                refreshSuggestions()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        preferences = KeyboardPreferences(this)
        suggestionEngine = SuggestionEngine(this)
        emojiRepository = EmojiRepository(this)
        clipboardRepository = ClipboardRepository(this)
        feedbackManager = KeyboardFeedbackManager(this)
        voiceController = VoiceInputController(
            context = this,
            onStateChanged = { listening, status ->
                containerView?.setVoiceStatus(listening, status)
            },
            onPartialResult = { _ -> },
            onFinalResult = { text ->
                TextInputProcessor.commitText(currentInputConnection, "$text ")
                refreshSuggestions()
            }
        )

        val initialSettings = preferences.current()
        currentLanguage = initialSettings.defaultLanguage
        currentPage = defaultPageForLanguage(currentLanguage)

        clipboardRepository.startObserving(
            isCaptureAllowed = {
                preferences.current().clipboardHistoryEnabled &&
                    !TextInputProcessor.isPasswordField(activeEditorInfo)
            },
            onChanged = {
                containerView?.clipboardPanelView?.refresh()
            }
        )

        val filter = IntentFilter(VoicePermissionActivity.ACTION_VOICE_RESULT)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(voiceResultReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            registerReceiver(voiceResultReceiver, filter)
        }

        serviceScope.launch {
            preferences.settings.collect { updated ->
                onSettingsUpdated(updated)
            }
        }
    }

    override fun onCreateInputView(): View {
        val view = KeyboardContainerView(
            context = this,
            preferences = preferences,
            emojiRepository = emojiRepository,
            clipboardRepository = clipboardRepository,
            keyboardListener = this,
            onSuggestionClicked = { word -> applySuggestion(word) },
            onEmojiSelected = { glyph -> commitEmoji(glyph) },
            onEmojiSearchModeChanged = { active ->
                if (active) {
                    // Use English or current page for comfortable emoji keyword search
                    applyLayoutToView()
                }
            },
            onPasteClipboard = { text ->
                TextInputProcessor.commitText(currentInputConnection, text)
                containerView?.setPanelMode(KeyboardContainerView.PanelMode.KEYBOARD)
                refreshSuggestions()
            },
            onOpenSettings = { openCompanionSettings() },
            onStopVoice = { voiceController.stopListening() }
        )
        containerView = view
        applyLayoutToView()
        refreshSuggestions()
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        activeEditorInfo = info
        val settings = preferences.current()
        containerView?.applySettings(settings)
        containerView?.setPanelMode(KeyboardContainerView.PanelMode.KEYBOARD)

        // Respect enabled language preferences
        if (currentLanguage == KeyboardLanguage.BANGLA && !settings.banglaEnabled && settings.englishEnabled) {
            switchLanguageTo(KeyboardLanguage.ENGLISH)
        } else if (currentLanguage == KeyboardLanguage.ENGLISH && !settings.englishEnabled && settings.banglaEnabled) {
            switchLanguageTo(KeyboardLanguage.BANGLA)
        }

        // Auto-capitalize at start of English sentence if enabled
        if (currentLanguage == KeyboardLanguage.ENGLISH && settings.autoCapitalizeEnglish &&
            currentPage == KeyboardPage.ENGLISH_LOWER &&
            TextInputProcessor.shouldAutoCapitalizeEnglish(currentInputConnection, info)
        ) {
            currentPage = KeyboardPage.ENGLISH_UPPER
        }

        applyLayoutToView()
        refreshSuggestions()
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        refreshSuggestions()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        voiceController.stopListening()
    }

    override fun onDestroy() {
        super.onDestroy()
        voiceController.stopListening()
        clipboardRepository.stopObserving()
        preferences.release()
        serviceScope.cancel()
        try {
            unregisterReceiver(voiceResultReceiver)
        } catch (_: Exception) {
        }
    }

    override fun onKeyPressed(key: KeySpec) {
        val settings = preferences.current()
        feedbackManager.performFeedback(key.action, settings)
        val ic = currentInputConnection

        // Route typing into Emoji Search bar when Emoji Search mode is active
        val container = containerView
        if (container != null && container.isEmojiSearchActive()) {
            when (key.action) {
                KeyAction.CHARACTER -> {
                    container.emojiPanelView.appendSearchText(key.commitText)
                    return
                }
                KeyAction.SPACE -> {
                    container.emojiPanelView.appendSearchText(" ")
                    return
                }
                KeyAction.BACKSPACE -> {
                    container.emojiPanelView.backspaceSearchText()
                    return
                }
                KeyAction.ENTER -> {
                    container.setPanelMode(KeyboardContainerView.PanelMode.EMOJI)
                    return
                }
                else -> {}
            }
        }

        when (key.action) {
            KeyAction.CHARACTER -> {
                if (key.commitText == "." || key.commitText == "!" || key.commitText == "?" || key.commitText == "\u0964") {
                    maybeAutocorrectAndLearn(settings)
                }
                TextInputProcessor.commitText(ic, key.commitText)

                // Single-shot Shift returns to Page 1 (Bangla) or Lowercase (English)
                if (currentPage == KeyboardPage.BANGLA_PAGE_2 && !isBanglaShiftLocked) {
                    currentPage = KeyboardPage.BANGLA_PAGE_1
                    applyLayoutToView()
                } else if (currentPage == KeyboardPage.ENGLISH_UPPER) {
                    currentPage = KeyboardPage.ENGLISH_LOWER
                    applyLayoutToView()
                }
                refreshSuggestions()
            }

            KeyAction.SHIFT -> {
                isBanglaShiftLocked = false
                currentPage = key.targetPage ?: when (currentPage) {
                    KeyboardPage.BANGLA_PAGE_1 -> KeyboardPage.BANGLA_PAGE_2
                    KeyboardPage.BANGLA_PAGE_2 -> KeyboardPage.BANGLA_PAGE_1
                    KeyboardPage.ENGLISH_LOWER -> KeyboardPage.ENGLISH_UPPER
                    KeyboardPage.ENGLISH_UPPER, KeyboardPage.ENGLISH_CAPS -> KeyboardPage.ENGLISH_LOWER
                    else -> currentPage
                }
                applyLayoutToView()
            }

            KeyAction.BACKSPACE -> {
                TextInputProcessor.performBackspace(ic)
                if (currentLanguage == KeyboardLanguage.ENGLISH && settings.autoCapitalizeEnglish &&
                    currentPage == KeyboardPage.ENGLISH_LOWER &&
                    TextInputProcessor.shouldAutoCapitalizeEnglish(ic, activeEditorInfo)
                ) {
                    currentPage = KeyboardPage.ENGLISH_UPPER
                    applyLayoutToView()
                }
                refreshSuggestions()
            }

            KeyAction.SPACE -> {
                maybeAutocorrectAndLearn(settings)
                TextInputProcessor.commitText(ic, " ")
                if (currentLanguage == KeyboardLanguage.ENGLISH && settings.autoCapitalizeEnglish &&
                    currentPage == KeyboardPage.ENGLISH_LOWER &&
                    TextInputProcessor.shouldAutoCapitalizeEnglish(ic, activeEditorInfo)
                ) {
                    currentPage = KeyboardPage.ENGLISH_UPPER
                    applyLayoutToView()
                }
                refreshSuggestions()
            }

            KeyAction.ENTER -> {
                maybeAutocorrectAndLearn(settings)
                TextInputProcessor.performEnter(ic, activeEditorInfo)
                if (currentLanguage == KeyboardLanguage.ENGLISH && settings.autoCapitalizeEnglish &&
                    currentPage == KeyboardPage.ENGLISH_LOWER
                ) {
                    currentPage = KeyboardPage.ENGLISH_UPPER
                    applyLayoutToView()
                }
                refreshSuggestions()
            }

            KeyAction.SWITCH_PAGE -> {
                isBanglaShiftLocked = false
                key.targetPage?.let {
                    currentPage = it
                    applyLayoutToView()
                }
            }

            KeyAction.EMOJI -> {
                containerView?.togglePanel(KeyboardContainerView.PanelMode.EMOJI)
            }
        }
    }

    override fun onShiftDoubleTapped() {
        val settings = preferences.current()
        feedbackManager.performFeedback(KeyAction.SHIFT, settings)
        if (currentLanguage == KeyboardLanguage.BANGLA) {
            isBanglaShiftLocked = true
            currentPage = KeyboardPage.BANGLA_PAGE_2
        } else {
            currentPage = if (currentPage == KeyboardPage.ENGLISH_CAPS) {
                KeyboardPage.ENGLISH_LOWER
            } else {
                KeyboardPage.ENGLISH_CAPS
            }
        }
        applyLayoutToView()
    }

    override fun onAlternateSelected(alternate: AlternateKey) {
        val settings = preferences.current()
        feedbackManager.performFeedback(KeyAction.CHARACTER, settings)
        val container = containerView
        if (container != null && container.isEmojiSearchActive()) {
            container.emojiPanelView.appendSearchText(alternate.commitText)
            return
        }
        TextInputProcessor.commitText(currentInputConnection, alternate.commitText)
        refreshSuggestions()
    }

    override fun onGlobePressed() {
        val settings = preferences.current()
        feedbackManager.performFeedback(KeyAction.SWITCH_PAGE, settings)
        if (settings.banglaEnabled && settings.englishEnabled) {
            val next = if (currentLanguage == KeyboardLanguage.BANGLA) {
                KeyboardLanguage.ENGLISH
            } else {
                KeyboardLanguage.BANGLA
            }
            switchLanguageTo(next)
        } else {
            // Only one language enabled here -> switch to system next IME
            switchToSystemNextInputMethod()
        }
    }

    override fun onGlobeLongPressed() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.showInputMethodPicker()
    }

    override fun onMicPressed() {
        val settings = preferences.current()
        feedbackManager.performFeedback(KeyAction.SWITCH_PAGE, settings)
        if (voiceController.isActive()) {
            voiceController.stopListening()
        } else {
            val locale = if (currentLanguage == KeyboardLanguage.BANGLA) "bn-BD" else "en-US"
            voiceController.startListening(locale)
        }
    }

    private fun switchLanguageTo(language: KeyboardLanguage) {
        currentLanguage = language
        isBanglaShiftLocked = false
        currentPage = defaultPageForLanguage(language)
        if (language == KeyboardLanguage.ENGLISH && preferences.current().autoCapitalizeEnglish &&
            TextInputProcessor.shouldAutoCapitalizeEnglish(currentInputConnection, activeEditorInfo)
        ) {
            currentPage = KeyboardPage.ENGLISH_UPPER
        }
        applyLayoutToView()
        refreshSuggestions()
    }

    private fun switchToSystemNextInputMethod() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            switchToNextInputMethod(false)
        } else {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        }
    }

    private fun defaultPageForLanguage(language: KeyboardLanguage): KeyboardPage =
        if (language == KeyboardLanguage.BANGLA) KeyboardPage.BANGLA_PAGE_1 else KeyboardPage.ENGLISH_LOWER

    private fun applyLayoutToView() {
        val settings = preferences.current()
        val spec = when (currentPage) {
            KeyboardPage.BANGLA_PAGE_1,
            KeyboardPage.BANGLA_PAGE_2,
            KeyboardPage.BANGLA_PAGE_3,
            KeyboardPage.BANGLA_PAGE_4 -> BanglaLayouts.forPage(currentPage, settings.showNumberRow)
            else -> EnglishLayouts.forPage(currentPage, settings.showNumberRow)
        }
        containerView?.setKeyboardLayout(spec)
    }

    private fun refreshSuggestions() {
        val container = containerView ?: return
        val settings = preferences.current()
        if (!settings.showSuggestions || TextInputProcessor.isNoSuggestionsField(activeEditorInfo)) {
            currentAutocorrectCandidate = null
            container.setSuggestions(emptyList())
            return
        }
        val word = TextInputProcessor.extractCurrentWord(currentInputConnection)
        val result = suggestionEngine.suggest(word, currentLanguage, settings.autocorrectEnabled)
        currentAutocorrectCandidate = result.autocorrectCandidate
        container.setSuggestions(result.candidates)
    }

    private fun applySuggestion(word: String) {
        val ic = currentInputConnection ?: return
        val current = TextInputProcessor.extractCurrentWord(ic)
        if (current.isNotEmpty()) {
            TextInputProcessor.replaceCurrentWord(ic, word, appendSpace = true)
        } else {
            TextInputProcessor.commitText(ic, "$word ")
        }
        if (!TextInputProcessor.isPasswordField(activeEditorInfo)) {
            suggestionEngine.learnWord(word, currentLanguage)
        }
        currentAutocorrectCandidate = null
        refreshSuggestions()
    }

    private fun maybeAutocorrectAndLearn(settings: KeyboardSettings) {
        if (TextInputProcessor.isPasswordField(activeEditorInfo)) return
        val ic = currentInputConnection ?: return
        val word = TextInputProcessor.extractCurrentWord(ic)
        val correction = currentAutocorrectCandidate
        if (settings.autocorrectEnabled && !correction.isNullOrBlank() && word.isNotBlank()) {
            TextInputProcessor.replaceCurrentWord(ic, correction, appendSpace = false)
            suggestionEngine.learnWord(correction, currentLanguage)
        } else if (word.length >= 2) {
            suggestionEngine.learnWord(word, currentLanguage)
        }
        currentAutocorrectCandidate = null
    }

    private fun commitEmoji(glyph: String) {
        TextInputProcessor.commitText(currentInputConnection, glyph)
        val container = containerView ?: return
        if (container.isEmojiSearchActive()) {
            container.setPanelMode(KeyboardContainerView.PanelMode.EMOJI)
        }
    }

    private fun onSettingsUpdated(settings: KeyboardSettings) {
        containerView?.applySettings(settings)
        applyLayoutToView()
        refreshSuggestions()
    }

    private fun openCompanionSettings() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(MainActivity.EXTRA_START_TAB, MainActivity.TAB_SETTINGS)
        }
        startActivity(intent)
    }
}
