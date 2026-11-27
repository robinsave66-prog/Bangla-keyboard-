package com.example.ime.ui

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.ime.emoji.EmojiCategory
import com.example.ime.emoji.EmojiEntry
import com.example.ime.emoji.EmojiRepository
import com.example.ime.theme.KeyboardThemePalette
import com.example.ime.theme.KeyboardThemePreset

/**
 * Native IME Emoji Panel featuring category tabs, recent emojis, and live bilingual Emoji Search.
 */
class EmojiPanelView(
    context: Context,
    private val emojiRepository: EmojiRepository,
    private val onEmojiSelected: (String) -> Unit,
    private val onBackspacePressed: () -> Unit,
    private val onBackToKeyboard: () -> Unit,
    private val onSearchFocusToggled: (Boolean) -> Unit
) : LinearLayout(context) {

    private var palette = KeyboardThemePalette.forPreset(KeyboardThemePreset.DARK_GREY)
    private var selectedCategory = EmojiCategory.SMILEYS
    private var searchQuery: String = ""
    private var isSearchActive: Boolean = false

    private val searchBarContainer: LinearLayout
    private val searchLabel: TextView
    private val clearSearchBtn: TextView
    private val categoryTabsLayout: LinearLayout
    private val emojiGrid: GridLayout
    private val backKeyBtn: TextView
    private val backspaceBtn: TextView

    init {
        orientation = VERTICAL
        layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        // Top search bar row
        searchBarContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(6), dp(10), dp(6))
        }
        searchLabel = TextView(context).apply {
            textSize = 14f
            setPadding(dp(12), dp(8), dp(12), dp(8))
            gravity = Gravity.CENTER_VERTICAL
            isSingleLine = true
            setOnClickListener {
                isSearchActive = !isSearchActive
                onSearchFocusToggled(isSearchActive)
                renderSearchBar()
            }
        }
        clearSearchBtn = TextView(context).apply {
            text = "✕"
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(6), dp(10), dp(6))
            visibility = GONE
            setOnClickListener {
                updateSearchQuery("")
            }
        }
        searchBarContainer.addView(searchLabel, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        searchBarContainer.addView(clearSearchBtn)
        addView(searchBarContainer)

        // Category tab strip
        val tabScroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
        }
        categoryTabsLayout = LinearLayout(context).apply {
            orientation = HORIZONTAL
            setPadding(dp(6), dp(2), dp(6), dp(4))
        }
        tabScroll.addView(categoryTabsLayout)
        addView(tabScroll)

        // Scrollable emoji grid
        val gridScroll = ScrollView(context).apply {
            layoutParams = LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(164))
            isVerticalScrollBarEnabled = true
        }
        emojiGrid = GridLayout(context).apply {
            columnCount = 8
            setPadding(dp(6), dp(4), dp(6), dp(6))
        }
        gridScroll.addView(emojiGrid)
        addView(gridScroll)

        // Bottom quick bar
        val bottomRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(4), dp(8), dp(6))
        }
        backKeyBtn = TextView(context).apply {
            text = "ক / ABC"
            textSize = 14f
            gravity = Gravity.CENTER
            minHeight = dp(38)
            setPadding(dp(14), dp(6), dp(14), dp(6))
            setOnClickListener {
                isSearchActive = false
                onSearchFocusToggled(false)
                onBackToKeyboard()
            }
        }
        val spacer = android.view.View(context)
        backspaceBtn = TextView(context).apply {
            text = "⌫"
            textSize = 18f
            gravity = Gravity.CENTER
            minHeight = dp(38)
            setPadding(dp(18), dp(6), dp(18), dp(6))
            setOnClickListener {
                if (isSearchActive && searchQuery.isNotEmpty()) {
                    updateSearchQuery(searchQuery.dropLast(1))
                } else {
                    onBackspacePressed()
                }
            }
        }
        bottomRow.addView(backKeyBtn)
        bottomRow.addView(spacer, LayoutParams(0, 1, 1f))
        bottomRow.addView(backspaceBtn)
        addView(bottomRow)

        refreshAll()
    }

    fun applyTheme(newPalette: KeyboardThemePalette) {
        palette = newPalette
        setBackgroundColor(palette.panelSurfaceBackground)
        refreshAll()
    }

    fun setSearchMode(active: Boolean) {
        isSearchActive = active
        renderSearchBar()
    }

    fun appendSearchText(text: String) {
        updateSearchQuery(searchQuery + text)
    }

    fun backspaceSearchText() {
        if (searchQuery.isNotEmpty()) {
            updateSearchQuery(searchQuery.dropLast(1))
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        clearSearchBtn.visibility = if (query.isNotEmpty()) VISIBLE else GONE
        renderSearchBar()
        renderEmojiGrid()
    }

    fun refreshAll() {
        setBackgroundColor(palette.panelSurfaceBackground)
        renderSearchBar()
        renderCategoryTabs()
        renderEmojiGrid()
        styleBottomButtons()
    }

    private fun renderSearchBar() {
        val bg = GradientDrawable().apply {
            setColor(palette.keyBackground)
            cornerRadius = dp(10).toFloat()
            if (isSearchActive) {
                setStroke(dp(1), palette.accentColor)
            }
        }
        searchLabel.background = bg
        searchLabel.setTextColor(if (searchQuery.isEmpty()) palette.secondaryTextColor else palette.keyTextColor)
        searchLabel.text = when {
            searchQuery.isNotEmpty() -> "🔍  $searchQuery"
            isSearchActive -> "🔍  Type to search emoji..."
            else -> "🔍  Search emojis (smile, হাসি, love, bd)..."
        }
        clearSearchBtn.setTextColor(palette.keyTextColor)
    }

    private fun renderCategoryTabs() {
        categoryTabsLayout.removeAllViews()
        EmojiCategory.entries.forEach { cat ->
            val selected = cat == selectedCategory && searchQuery.isEmpty()
            val tab = TextView(context).apply {
                text = "${cat.icon} ${cat.label}"
                textSize = 12.5f
                setTextColor(if (selected) palette.keyTextColor else palette.secondaryTextColor)
                setPadding(dp(10), dp(6), dp(10), dp(6))
                if (selected) {
                    background = GradientDrawable().apply {
                        setColor(palette.keyBackground)
                        cornerRadius = dp(8).toFloat()
                    }
                }
                setOnClickListener {
                    selectedCategory = cat
                    if (searchQuery.isNotEmpty()) {
                        searchQuery = ""
                        clearSearchBtn.visibility = GONE
                        renderSearchBar()
                    }
                    renderCategoryTabs()
                    renderEmojiGrid()
                }
            }
            categoryTabsLayout.addView(tab)
        }
    }

    private fun renderEmojiGrid() {
        emojiGrid.removeAllViews()
        val items: List<EmojiEntry> = if (searchQuery.isNotBlank()) {
            emojiRepository.search(searchQuery)
        } else {
            emojiRepository.getByCategory(selectedCategory)
        }

        if (items.isEmpty()) {
            val empty = TextView(context).apply {
                text = "No emojis found for \"$searchQuery\""
                textSize = 13f
                setTextColor(palette.secondaryTextColor)
                setPadding(dp(12), dp(24), dp(12), dp(24))
            }
            emojiGrid.addView(empty)
            return
        }

        items.forEach { entry ->
            val cell = TextView(context).apply {
                text = entry.glyph
                textSize = 23f
                gravity = Gravity.CENTER
                minWidth = dp(42)
                minHeight = dp(42)
                setPadding(dp(4), dp(4), dp(4), dp(4))
                setOnClickListener {
                    emojiRepository.recordUsage(entry.glyph)
                    onEmojiSelected(entry.glyph)
                }
            }
            val lp = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }
            emojiGrid.addView(cell, lp)
        }
    }

    private fun styleBottomButtons() {
        val btnBg1 = GradientDrawable().apply {
            setColor(palette.specialKeyBackground)
            cornerRadius = dp(8).toFloat()
        }
        val btnBg2 = GradientDrawable().apply {
            setColor(palette.specialKeyBackground)
            cornerRadius = dp(8).toFloat()
        }
        backKeyBtn.background = btnBg1
        backKeyBtn.setTextColor(palette.keyTextColor)
        backspaceBtn.background = btnBg2
        backspaceBtn.setTextColor(palette.keyTextColor)
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value.toFloat(), resources.displayMetrics).toInt()
}
