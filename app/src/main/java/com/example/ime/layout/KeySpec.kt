package com.example.ime.layout

enum class KeyAction {
    CHARACTER,
    SHIFT,
    BACKSPACE,
    SPACE,
    ENTER,
    SWITCH_PAGE,
    EMOJI
}

data class AlternateKey(
    val displayLabel: String,
    val commitText: String = displayLabel
)

data class KeySpec(
    val id: String,
    val displayLabel: String,
    val commitText: String = "",
    val action: KeyAction = KeyAction.CHARACTER,
    val targetPage: KeyboardPage? = null,
    val weight: Float = 1f,
    val isSpecial: Boolean = false,
    val isShiftActive: Boolean = false,
    val isCapsLocked: Boolean = false,
    val cornerBadge: String? = null,
    val alternates: List<AlternateKey> = emptyList(),
    val contentDescription: String = displayLabel
)

data class KeyboardRow(
    val keys: List<KeySpec>,
    val rowIndex: Int
)

data class KeyboardLayoutSpec(
    val page: KeyboardPage,
    val rows: List<KeyboardRow>,
    val language: KeyboardLanguage
)
