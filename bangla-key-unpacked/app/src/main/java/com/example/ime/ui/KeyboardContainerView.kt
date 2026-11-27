package com.example.ime.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ime.clipboard.ClipboardRepository
import com.example.ime.emoji.EmojiRepository
import com.example.ime.layout.KeyboardLayoutSpec
import com.example.ime.prefs.KeyboardPreferences
import com.example.ime.prefs.KeyboardSettings
import com.example.ime.theme.KeyboardThemePalette

/**
 * Root native IME container integrating:
 * 1. Top rounded charcoal suggestion bar (3 suggestion slots with vertical dividers + subtle Clipboard & Settings icons).
 * 2. Active voice typing status banner (when listening).
 * 3. Main BanglaKeyboardView (or EmojiPanelView / ClipboardPanelView).
 */
class KeyboardContainerView(
    context: Context,
    private val preferences: KeyboardPreferences,
    private val emojiRepository: EmojiRepository,
    private val clipboardRepository: ClipboardRepository,
    keyboardListener: BanglaKeyboardView.Listener,
    private val onSuggestionClicked: (String) -> Unit,
    private val onEmojiSelected: (String) -> Unit,
    private val onEmojiSearchModeChanged: (Boolean) -> Unit,
    private val onPasteClipboard: (String) -> Unit,
    private val onOpenSettings: () -> Unit,
    private val onStopVoice: () -> Unit
) : LinearLayout(context) {

    enum class PanelMode { KEYBOARD, EMOJI, CLIPBOARD }

    private var currentMode = PanelMode.KEYBOARD
    private var emojiSearchActive = false
    private var currentPalette = preferences.current().toPalette()

    private val bengaliTypeface: Typeface = try {
        ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
    } catch (_: Exception) {
        Typeface.DEFAULT
    }

    val suggestionBar: LinearLayout
    private val clipboardButton: TextView
    private val settingsButton: TextView
    private val suggestionViews = ArrayList<TextView>(3)
    private val dividerViews = ArrayList<View>(2)

    private val voiceBanner: LinearLayout
    private val voiceStatusText: TextView
    private val voiceStopBtn: TextView

    val keyboardView: BanglaKeyboardView
    val emojiPanelView: EmojiPanelView
    val clipboardPanelView: ClipboardPanelView

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        // Suggestion bar matching reference images (3 equal slots separated by vertical dividers)
        suggestionBar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42))
            setPadding(dp(4), dp(4), dp(4), dp(2))
        }

        clipboardButton = TextView(context).apply {
            text = "📋"
            textSize = 15f
            gravity = Gravity.CENTER
            minWidth = dp(40)
            minHeight = dp(36)
            contentDescription = "Clipboard history"
            setOnClickListener {
                togglePanel(if (currentMode == PanelMode.CLIPBOARD) PanelMode.KEYBOARD else PanelMode.CLIPBOARD)
            }
        }
        suggestionBar.addView(clipboardButton)

        for (i in 0 until 3) {
            val tv = TextView(context).apply {
                textSize = 16.5f
                typeface = bengaliTypeface
                gravity = Gravity.CENTER
                isSingleLine = true
                setPadding(dp(6), dp(2), dp(6), dp(2))
                setOnClickListener {
                    val word = text?.toString()?.trim().orEmpty()
                    if (word.isNotEmpty()) {
                        onSuggestionClicked(word)
                    }
                }
            }
            suggestionViews.add(tv)
            suggestionBar.addView(tv, LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f))
            if (i < 2) {
                val div = View(context).apply {
                    layoutParams = LayoutParams(dp(1), dp(20)).apply {
                        gravity = Gravity.CENTER_VERTICAL
                    }
                }
                dividerViews.add(div)
                suggestionBar.addView(div)
            }
        }

        settingsButton = TextView(context).apply {
            text = "⚙"
            textSize = 17f
            gravity = Gravity.CENTER
            minWidth = dp(40)
            minHeight = dp(36)
            contentDescription = "Keyboard settings"
            setOnClickListener { onOpenSettings() }
        }
        suggestionBar.addView(settingsButton)
        addView(suggestionBar)

        // Voice banner (hidden until mic tapped)
        voiceBanner = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(6), dp(14), dp(6))
            visibility = GONE
        }
        voiceStatusText = TextView(context).apply {
            textSize = 14f
            typeface = bengaliTypeface
            text = "Listening..."
        }
        voiceStopBtn = TextView(context).apply {
            text = "Stop"
            textSize = 13f
            setPadding(dp(12), dp(4), dp(12), dp(4))
            setOnClickListener { onStopVoice() }
        }
        voiceBanner.addView(voiceStatusText, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        voiceBanner.addView(voiceStopBtn)
        addView(voiceBanner)

        // Main Keyboard View
        keyboardView = BanglaKeyboardView(context).apply {
            listener = keyboardListener
            layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        addView(keyboardView)

        // Emoji Panel
        emojiPanelView = EmojiPanelView(
            context = context,
            emojiRepository = emojiRepository,
            onEmojiSelected = onEmojiSelected,
            onBackspacePressed = {
                keyboardListener.onKeyPressed(
                    com.example.ime.layout.KeySpec(
                        id = "emoji_bs",
                        displayLabel = "",
                        action = com.example.ime.layout.KeyAction.BACKSPACE
                    )
                )
            },
            onBackToKeyboard = {
                emojiSearchActive = false
                setPanelMode(PanelMode.KEYBOARD)
            },
            onSearchFocusToggled = { active ->
                emojiSearchActive = active
                onEmojiSearchModeChanged(active)
                updateVisibility()
            }
        ).apply { visibility = GONE }
        addView(emojiPanelView)

        // Clipboard Panel
        clipboardPanelView = ClipboardPanelView(
            context = context,
            clipboardRepository = clipboardRepository,
            preferences = preferences,
            onPasteText = onPasteClipboard,
            onBackToKeyboard = { setPanelMode(PanelMode.KEYBOARD) }
        ).apply { visibility = GONE }
        addView(clipboardPanelView)

        applySettings(preferences.current())
    }

    fun applySettings(settings: KeyboardSettings) {
        currentPalette = settings.toPalette()
        applyPalette(currentPalette, settings.showSuggestions)
    }

    fun applyPalette(palette: KeyboardThemePalette, showSuggestions: Boolean = true) {
        currentPalette = palette

        // Rounded top container background matching reference screenshots
        background = GradientDrawable().apply {
            setColor(palette.keyboardBackground)
            cornerRadii = floatArrayOf(
                dp(18).toFloat(), dp(18).toFloat(),
                dp(18).toFloat(), dp(18).toFloat(),
                0f, 0f, 0f, 0f
            )
        }

        suggestionBar.visibility = if (showSuggestions) VISIBLE else GONE
        suggestionBar.setBackgroundColor(Color.TRANSPARENT)

        clipboardButton.setTextColor(palette.secondaryTextColor)
        settingsButton.setTextColor(palette.secondaryTextColor)

        suggestionViews.forEach {
            it.setTextColor(palette.keyTextColor)
        }
        dividerViews.forEach {
            it.setBackgroundColor(palette.suggestionDivider)
        }

        voiceBanner.setBackgroundColor(palette.panelSurfaceBackground)
        voiceStatusText.setTextColor(palette.accentColor)
        voiceStopBtn.setTextColor(palette.keyTextColor)
        voiceStopBtn.background = GradientDrawable().apply {
            setColor(palette.keyBackground)
            cornerRadius = dp(8).toFloat()
        }

        keyboardView.setThemePalette(palette)
        emojiPanelView.applyTheme(palette)
        clipboardPanelView.applyTheme(palette)
    }

    fun setKeyboardLayout(spec: KeyboardLayoutSpec) {
        keyboardView.setKeyboardLayout(spec)
    }

    fun setSuggestions(words: List<String>) {
        for (i in 0 until 3) {
            suggestionViews[i].text = words.getOrElse(i) { "" }
        }
    }

    fun setVoiceStatus(active: Boolean, status: String) {
        if (!active && status.isBlank()) {
            voiceBanner.visibility = GONE
        } else {
            voiceBanner.visibility = VISIBLE
            voiceStatusText.text = if (active) "🎙  $status" else status
            voiceStopBtn.visibility = if (active) VISIBLE else GONE
        }
    }

    fun togglePanel(target: PanelMode) {
        if (currentMode == target) {
            setPanelMode(PanelMode.KEYBOARD)
        } else {
            setPanelMode(target)
        }
    }

    fun setPanelMode(mode: PanelMode) {
        currentMode = mode
        if (mode != PanelMode.EMOJI) {
            emojiSearchActive = false
            emojiPanelView.setSearchMode(false)
            onEmojiSearchModeChanged(false)
        } else {
            emojiPanelView.refreshAll()
        }
        if (mode == PanelMode.CLIPBOARD) {
            clipboardPanelView.refresh()
        }
        updateVisibility()
    }

    fun isEmojiSearchActive(): Boolean = currentMode == PanelMode.EMOJI && emojiSearchActive

    private fun updateVisibility() {
        when (currentMode) {
            PanelMode.KEYBOARD -> {
                keyboardView.visibility = VISIBLE
                emojiPanelView.visibility = GONE
                clipboardPanelView.visibility = GONE
            }
            PanelMode.EMOJI -> {
                emojiPanelView.visibility = VISIBLE
                clipboardPanelView.visibility = GONE
                // When Emoji Search is active, keep the keyboard visible below Emoji panel so user can type search keywords!
                keyboardView.visibility = if (emojiSearchActive) VISIBLE else GONE
            }
            PanelMode.CLIPBOARD -> {
                keyboardView.visibility = GONE
                emojiPanelView.visibility = GONE
                clipboardPanelView.visibility = VISIBLE
            }
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
