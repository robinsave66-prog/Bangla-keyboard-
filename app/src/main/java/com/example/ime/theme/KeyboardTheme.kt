package com.example.ime.theme

import android.graphics.Color

enum class KeyboardThemePreset(val id: String, val displayName: String) {
    DARK_GREY("dark_grey", "Dark Grey (Default)"),
    LIGHT("light", "Light"),
    DARK_BLACK("dark_black", "Dark Black"),
    NAVY_BLUE("navy_blue", "Navy Blue"),
    BLACK_GOLD("black_gold", "Black & Gold")
}

data class KeyboardThemePalette(
    val preset: KeyboardThemePreset,
    val keyboardBackground: Int,
    val suggestionBarBackground: Int,
    val suggestionDivider: Int,
    val keyBackground: Int,
    val keyPressedBackground: Int,
    val specialKeyBackground: Int,
    val specialKeyPressedBackground: Int,
    val keyTextColor: Int,
    val secondaryTextColor: Int,
    val iconColor: Int,
    val accentColor: Int,
    val popupBackground: Int,
    val popupTextColor: Int,
    val panelSurfaceBackground: Int,
    val cornerRadiusDp: Float,
    val keySpacingHorizontalDp: Float,
    val keySpacingVerticalDp: Float,
    val fontSizeSp: Float,
    val heightMultiplier: Float
) {
    companion object {
        fun forPreset(
            preset: KeyboardThemePreset,
            customBgColor: Int? = null,
            customKeyColor: Int? = null,
            customTextColor: Int? = null,
            cornerRadiusDp: Float = 8f,
            keySpacingDp: Float = 5f,
            fontSizeSp: Float = 21f,
            heightMultiplier: Float = 1.0f
        ): KeyboardThemePalette {
            val base = when (preset) {
                // Exact colors sampled from reference screenshots (#343436 bg, #717171 keys, #FFFFFF glyphs)
                KeyboardThemePreset.DARK_GREY -> KeyboardThemePalette(
                    preset = preset,
                    keyboardBackground = Color.parseColor("#343436"),
                    suggestionBarBackground = Color.parseColor("#343436"),
                    suggestionDivider = Color.parseColor("#4D4D50"),
                    keyBackground = Color.parseColor("#717171"),
                    keyPressedBackground = Color.parseColor("#8C8C8F"),
                    specialKeyBackground = Color.parseColor("#717171"),
                    specialKeyPressedBackground = Color.parseColor("#8C8C8F"),
                    keyTextColor = Color.WHITE,
                    secondaryTextColor = Color.parseColor("#B5B5B8"),
                    iconColor = Color.WHITE,
                    accentColor = Color.parseColor("#10B981"),
                    popupBackground = Color.parseColor("#868689"),
                    popupTextColor = Color.WHITE,
                    panelSurfaceBackground = Color.parseColor("#2A2A2C"),
                    cornerRadiusDp = cornerRadiusDp,
                    keySpacingHorizontalDp = keySpacingDp,
                    keySpacingVerticalDp = (keySpacingDp * 1.45f).coerceIn(4f, 12f),
                    fontSizeSp = fontSizeSp,
                    heightMultiplier = heightMultiplier
                )
                KeyboardThemePreset.LIGHT -> KeyboardThemePalette(
                    preset = preset,
                    keyboardBackground = Color.parseColor("#ECEFF4"),
                    suggestionBarBackground = Color.parseColor("#E5E9F0"),
                    suggestionDivider = Color.parseColor("#CBD2DC"),
                    keyBackground = Color.parseColor("#FFFFFF"),
                    keyPressedBackground = Color.parseColor("#DCE2EB"),
                    specialKeyBackground = Color.parseColor("#D8DEE9"),
                    specialKeyPressedBackground = Color.parseColor("#C5CEDB"),
                    keyTextColor = Color.parseColor("#181A1F"),
                    secondaryTextColor = Color.parseColor("#5C6470"),
                    iconColor = Color.parseColor("#181A1F"),
                    accentColor = Color.parseColor("#2563EB"),
                    popupBackground = Color.parseColor("#FFFFFF"),
                    popupTextColor = Color.parseColor("#181A1F"),
                    panelSurfaceBackground = Color.parseColor("#E2E7EE"),
                    cornerRadiusDp = cornerRadiusDp,
                    keySpacingHorizontalDp = keySpacingDp,
                    keySpacingVerticalDp = (keySpacingDp * 1.45f).coerceIn(4f, 12f),
                    fontSizeSp = fontSizeSp,
                    heightMultiplier = heightMultiplier
                )
                KeyboardThemePreset.DARK_BLACK -> KeyboardThemePalette(
                    preset = preset,
                    keyboardBackground = Color.parseColor("#0A0A0C"),
                    suggestionBarBackground = Color.parseColor("#101013"),
                    suggestionDivider = Color.parseColor("#26262B"),
                    keyBackground = Color.parseColor("#222226"),
                    keyPressedBackground = Color.parseColor("#38383E"),
                    specialKeyBackground = Color.parseColor("#18181C"),
                    specialKeyPressedBackground = Color.parseColor("#2E2E34"),
                    keyTextColor = Color.parseColor("#F5F5F7"),
                    secondaryTextColor = Color.parseColor("#9A9AA0"),
                    iconColor = Color.parseColor("#F5F5F7"),
                    accentColor = Color.parseColor("#10B981"),
                    popupBackground = Color.parseColor("#323238"),
                    popupTextColor = Color.WHITE,
                    panelSurfaceBackground = Color.parseColor("#121216"),
                    cornerRadiusDp = cornerRadiusDp,
                    keySpacingHorizontalDp = keySpacingDp,
                    keySpacingVerticalDp = (keySpacingDp * 1.45f).coerceIn(4f, 12f),
                    fontSizeSp = fontSizeSp,
                    heightMultiplier = heightMultiplier
                )
                KeyboardThemePreset.NAVY_BLUE -> KeyboardThemePalette(
                    preset = preset,
                    keyboardBackground = Color.parseColor("#0F172A"),
                    suggestionBarBackground = Color.parseColor("#111C33"),
                    suggestionDivider = Color.parseColor("#243452"),
                    keyBackground = Color.parseColor("#1E293B"),
                    keyPressedBackground = Color.parseColor("#334155"),
                    specialKeyBackground = Color.parseColor("#283548"),
                    specialKeyPressedBackground = Color.parseColor("#3B4C66"),
                    keyTextColor = Color.parseColor("#F8FAFC"),
                    secondaryTextColor = Color.parseColor("#94A3B8"),
                    iconColor = Color.parseColor("#F8FAFC"),
                    accentColor = Color.parseColor("#38BDF8"),
                    popupBackground = Color.parseColor("#334155"),
                    popupTextColor = Color.WHITE,
                    panelSurfaceBackground = Color.parseColor("#0C1322"),
                    cornerRadiusDp = cornerRadiusDp,
                    keySpacingHorizontalDp = keySpacingDp,
                    keySpacingVerticalDp = (keySpacingDp * 1.45f).coerceIn(4f, 12f),
                    fontSizeSp = fontSizeSp,
                    heightMultiplier = heightMultiplier
                )
                KeyboardThemePreset.BLACK_GOLD -> KeyboardThemePalette(
                    preset = preset,
                    keyboardBackground = Color.parseColor("#0E0D0B"),
                    suggestionBarBackground = Color.parseColor("#14120E"),
                    suggestionDivider = Color.parseColor("#332B18"),
                    keyBackground = Color.parseColor("#232018"),
                    keyPressedBackground = Color.parseColor("#3A3324"),
                    specialKeyBackground = Color.parseColor("#1B1811"),
                    specialKeyPressedBackground = Color.parseColor("#2E281B"),
                    keyTextColor = Color.parseColor("#FDE047"),
                    secondaryTextColor = Color.parseColor("#C2A84E"),
                    iconColor = Color.parseColor("#FACC15"),
                    accentColor = Color.parseColor("#FACC15"),
                    popupBackground = Color.parseColor("#332B18"),
                    popupTextColor = Color.parseColor("#FEF08A"),
                    panelSurfaceBackground = Color.parseColor("#15130E"),
                    cornerRadiusDp = cornerRadiusDp,
                    keySpacingHorizontalDp = keySpacingDp,
                    keySpacingVerticalDp = (keySpacingDp * 1.45f).coerceIn(4f, 12f),
                    fontSizeSp = fontSizeSp,
                    heightMultiplier = heightMultiplier
                )
            }

            val resolvedBg = customBgColor ?: base.keyboardBackground
            val resolvedKey = customKeyColor ?: base.keyBackground
            val resolvedText = customTextColor ?: base.keyTextColor
            return base.copy(
                keyboardBackground = resolvedBg,
                suggestionBarBackground = customBgColor ?: base.suggestionBarBackground,
                keyBackground = resolvedKey,
                specialKeyBackground = customKeyColor ?: base.specialKeyBackground,
                keyTextColor = resolvedText,
                iconColor = customTextColor ?: base.iconColor
            )
        }
    }
}
