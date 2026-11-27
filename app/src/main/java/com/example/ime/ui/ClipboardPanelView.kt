package com.example.ime.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.ime.clipboard.ClipboardEntry
import com.example.ime.clipboard.ClipboardRepository
import com.example.ime.prefs.KeyboardPreferences
import com.example.ime.theme.KeyboardThemePalette
import com.example.ime.theme.KeyboardThemePreset

/**
 * Native IME Clipboard History Panel allowing paste, pin, delete, clear, and capture toggle.
 */
class ClipboardPanelView(
    context: Context,
    private val clipboardRepository: ClipboardRepository,
    private val preferences: KeyboardPreferences,
    private val onPasteText: (String) -> Unit,
    private val onBackToKeyboard: () -> Unit
) : LinearLayout(context) {

    private var palette = KeyboardThemePalette.forPreset(KeyboardThemePreset.DARK_GREY)
    private val titleView: TextView
    private val toggleCaptureBtn: TextView
    private val clearAllBtn: TextView
    private val backBtn: TextView
    private val listContainer: LinearLayout

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val header = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(8), dp(10), dp(6))
        }

        titleView = TextView(context).apply {
            text = "Clipboard"
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        toggleCaptureBtn = TextView(context).apply {
            textSize = 12f
            setPadding(dp(10), dp(5), dp(10), dp(5))
            setOnClickListener {
                preferences.update { it.copy(clipboardHistoryEnabled = !it.clipboardHistoryEnabled) }
                refresh()
            }
        }
        clearAllBtn = TextView(context).apply {
            text = "Clear"
            textSize = 12f
            setPadding(dp(10), dp(5), dp(10), dp(5))
            setOnClickListener {
                clipboardRepository.clearUnpinnedOrAll(includePinned = true)
                refresh()
            }
        }
        backBtn = TextView(context).apply {
            text = "Back"
            textSize = 12.5f
            setPadding(dp(12), dp(5), dp(12), dp(5))
            setOnClickListener { onBackToKeyboard() }
        }

        header.addView(titleView, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(toggleCaptureBtn, LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginEnd = dp(6)
        })
        header.addView(clearAllBtn, LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            marginEnd = dp(6)
        })
        header.addView(backBtn)
        addView(header)

        val scroll = ScrollView(context).apply {
            layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(200))
        }
        listContainer = LinearLayout(context).apply {
            orientation = VERTICAL
            setPadding(dp(10), dp(2), dp(10), dp(10))
        }
        scroll.addView(listContainer)
        addView(scroll)

        refresh()
    }

    fun applyTheme(newPalette: KeyboardThemePalette) {
        palette = newPalette
        refresh()
    }

    fun refresh() {
        setBackgroundColor(palette.panelSurfaceBackground)
        titleView.setTextColor(palette.keyTextColor)

        val captureOn = preferences.current().clipboardHistoryEnabled
        toggleCaptureBtn.text = if (captureOn) "History: ON" else "History: OFF"
        toggleCaptureBtn.setTextColor(if (captureOn) palette.accentColor else palette.secondaryTextColor)
        toggleCaptureBtn.background = roundedPill(palette.specialKeyBackground, 8)

        clearAllBtn.setTextColor(palette.keyTextColor)
        clearAllBtn.background = roundedPill(palette.specialKeyBackground, 8)

        backBtn.setTextColor(palette.keyTextColor)
        backBtn.background = roundedPill(palette.specialKeyBackground, 8)

        listContainer.removeAllViews()
        val entries: List<ClipboardEntry> = clipboardRepository.getEntries()
        if (entries.isEmpty()) {
            val empty = TextView(context).apply {
                text = if (captureOn) {
                    "No copied items yet. Copy any text to see it here."
                } else {
                    "Clipboard history is paused. Tap 'History: OFF' to enable."
                }
                textSize = 13f
                gravity = Gravity.CENTER
                setTextColor(palette.secondaryTextColor)
                setPadding(dp(16), dp(36), dp(16), dp(36))
            }
            listContainer.addView(empty)
            return
        }

        entries.forEach { entry ->
            val card = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = roundedPill(palette.keyBackground, 10)
                setPadding(dp(12), dp(10), dp(8), dp(10))
            }
            val textView = TextView(context).apply {
                text = entry.text
                textSize = 14f
                maxLines = 2
                ellipsize = TextUtils.TruncateAt.END
                setTextColor(palette.keyTextColor)
                setOnClickListener { onPasteText(entry.text) }
            }
            val pinBtn = TextView(context).apply {
                text = if (entry.isPinned) "📌" else "📍"
                textSize = 14f
                setPadding(dp(8), dp(6), dp(8), dp(6))
                setOnClickListener {
                    clipboardRepository.togglePin(entry.id)
                    refresh()
                }
            }
            val delBtn = TextView(context).apply {
                text = "🗑"
                textSize = 14f
                setPadding(dp(8), dp(6), dp(8), dp(6))
                setOnClickListener {
                    clipboardRepository.deleteEntry(entry.id)
                    refresh()
                }
            }
            card.addView(textView, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            card.addView(pinBtn)
            card.addView(delBtn)
            val lp = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                bottomMargin = dp(6)
            }
            listContainer.addView(card, lp)
        }
    }

    private fun roundedPill(color: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
