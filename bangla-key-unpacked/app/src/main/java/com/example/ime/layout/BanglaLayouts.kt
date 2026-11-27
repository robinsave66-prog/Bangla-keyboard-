package com.example.ime.layout

/**
 * Fixed, immutable layout definitions for all four Bengali reference keyboard pages.
 * Every key position, order, Unicode sequence, and relative proportion strictly matches
 * the four reference screenshots. Theme changes, height scaling, or screen resizing
 * never alter key order or positions.
 */
object BanglaLayouts {

    private const val DOTTED_CIRCLE = "\u25CC"

    private fun dotted(ch: String): String = "$DOTTED_CIRCLE$ch"

    val numberRow: KeyboardRow = KeyboardRow(
        rowIndex = -1,
        keys = listOf(
            charKey("bn_num_1", "\u09E7", alternates = listOf(alt("1"))),
            charKey("bn_num_2", "\u09E8", alternates = listOf(alt("2"))),
            charKey("bn_num_3", "\u09E9", alternates = listOf(alt("3"))),
            charKey("bn_num_4", "\u09EA", alternates = listOf(alt("4"))),
            charKey("bn_num_5", "\u09EB", alternates = listOf(alt("5"))),
            charKey("bn_num_6", "\u09EC", alternates = listOf(alt("6"))),
            charKey("bn_num_7", "\u09ED", alternates = listOf(alt("7"))),
            charKey("bn_num_8", "\u09EE", alternates = listOf(alt("8"))),
            charKey("bn_num_9", "\u09EF", alternates = listOf(alt("9"))),
            charKey("bn_num_0", "\u09E6", alternates = listOf(alt("0")))
        )
    )

    // PAGE 1 — Exact Reference Image 1
    // Row 1 (11 keys): ৌ ৈ া ী ূ ব হ গ দ জ ড
    // Row 2 (11 keys): ো ে ্ ি ু প র ক ত চ ট
    // Row 3 (10 keys): [Shift] ং ম ন ল স শ য ্য [Backspace]
    // Row 4 (4 keys):  ১২৩ [Emoji] [Space (ক)] [Enter]
    val page1: KeyboardLayoutSpec = KeyboardLayoutSpec(
        page = KeyboardPage.BANGLA_PAGE_1,
        language = KeyboardLanguage.BANGLA,
        rows = listOf(
            KeyboardRow(
                rowIndex = 0,
                keys = listOf(
                    markKey("p1_au_sign", "\u09CC", "Au vowel sign", listOf(alt("\u0994"))),
                    markKey("p1_ai_sign", "\u09C8", "Ai vowel sign", listOf(alt("\u0990"))),
                    markKey("p1_aa_sign", "\u09BE", "Aa vowel sign", listOf(alt("\u0986"))),
                    markKey("p1_ii_sign", "\u09C0", "Ii vowel sign", listOf(alt("\u0988"))),
                    markKey("p1_uu_sign", "\u09C2", "Uu vowel sign", listOf(alt("\u098A"))),
                    charKey("p1_ba", "\u09AC", "Ba", listOf(alt(dotted("\u09CD\u09AC"), "\u09CD\u09AC"))),
                    charKey("p1_ha", "\u09B9", "Ha", listOf(alt("\u09B9\u09CD\u09AE"), alt("\u09B9\u09CD\u09A8"))),
                    charKey("p1_ga", "\u0997", "Ga", listOf(alt("\u0997\u09CD\u09A7"))),
                    charKey("p1_da", "\u09A6", "Da", listOf(alt("\u09A6\u09CD\u09A6"), alt("\u09A6\u09CD\u09A7"), alt("\u09A6\u09CD\u09AC"))),
                    charKey("p1_ja", "\u099C", "Ja", listOf(alt("\u099C\u09CD\u099E"))),
                    charKey("p1_dda", "\u09A1", "Dda", listOf(alt("\u09DC")))
                )
            ),
            KeyboardRow(
                rowIndex = 1,
                keys = listOf(
                    markKey("p1_o_sign", "\u09CB", "O vowel sign", listOf(alt("\u0993"))),
                    markKey("p1_e_sign", "\u09C7", "E vowel sign", listOf(alt("\u098F"))),
                    markKey("p1_virama", "\u09CD", "Hasanta", listOf(alt("\u200C", "\u200C"), alt("\u200D", "\u200D"))),
                    markKey("p1_i_sign", "\u09BF", "I vowel sign", listOf(alt("\u0987"))),
                    markKey("p1_u_sign", "\u09C1", "U vowel sign", listOf(alt("\u0989"))),
                    charKey("p1_pa", "\u09AA", "Pa", listOf(alt("\u09AA\u09CD\u09B0"))),
                    charKey("p1_ra", "\u09B0", "Ra", listOf(alt(dotted("\u09CD\u09B0"), "\u09CD\u09B0"), alt(dotted("\u09B0\u09CD"), "\u09B0\u09CD"), alt("\u09DC"), alt("\u09DD"))),
                    charKey("p1_ka", "\u0995", "Ka", listOf(alt("\u0995\u09CD\u09B7"), alt("\u0995\u09CD\u09A4"), alt("\u0995\u09CD\u09B0"))),
                    charKey("p1_ta", "\u09A4", "Ta", listOf(alt("\u09A4\u09CD\u09A4"), alt("\u09A4\u09CD\u09B0"), alt("\u09CE"))),
                    charKey("p1_ca", "\u099A", "Ca", listOf(alt("\u099A\u09CD\u099B"))),
                    charKey("p1_tta", "\u099F", "Tta", listOf(alt("\u099F\u09CD\u099F")))
                )
            ),
            KeyboardRow(
                rowIndex = 2,
                keys = listOf(
                    shiftKey("p1_shift", targetPage = KeyboardPage.BANGLA_PAGE_2, active = false),
                    markKey("p1_anusvara", "\u0982", "Anusvara", listOf(alt(dotted("\u0981"), "\u0981"))),
                    charKey("p1_ma", "\u09AE", "Ma", listOf(alt(dotted("\u09CD\u09AE"), "\u09CD\u09AE"))),
                    charKey("p1_na", "\u09A8", "Na", listOf(alt(dotted("\u09CD\u09A8"), "\u09CD\u09A8"), alt("\u09A8\u09CD\u09A4"), alt("\u09A8\u09CD\u09A6"))),
                    charKey("p1_la", "\u09B2", "La", listOf(alt(dotted("\u09CD\u09B2"), "\u09CD\u09B2"))),
                    charKey("p1_sa", "\u09B8", "Sa", listOf(alt("\u09B8\u09CD\u09A4"), alt("\u09B8\u09CD\u09AA"), alt("\u09B8\u09CD\u09AC"))),
                    charKey("p1_sha", "\u09B6", "Sha", listOf(alt("\u09B6\u09CD\u09B0"), alt("\u09B6\u09CD\u099A"))),
                    charKey("p1_ya", "\u09AF", "Ya", listOf(alt("\u09DF"))),
                    markKey("p1_yaphala", "\u09CD\u09AF", "Ya-phala"),
                    backspaceKey("p1_backspace")
                )
            ),
            bottomRow(
                switchId = "p1_to_123",
                switchLabel = "\u09E7\u09E8\u09E9",
                targetPage = KeyboardPage.BANGLA_PAGE_3
            )
        )
    )

    // PAGE 2 — Exact Reference Image 2 (Shifted Bengali)
    // Row 1 (11 keys): ঔ ঐ আ ঈ ঊ ভ ঙ ঘ ধ ঝ ঢ
    // Row 2 (11 keys): ও এ অ ই উ ফ ৃ খ থ ছ ঠ
    // Row 3 (10 keys): [Shift Active] ঁ ঞ ণ ক্ষ ষ ঋ য় ৎ [Backspace]
    // Row 4 (4 keys):  ১২৩ [Emoji] [Space (ক)] [Enter]
    val page2: KeyboardLayoutSpec = KeyboardLayoutSpec(
        page = KeyboardPage.BANGLA_PAGE_2,
        language = KeyboardLanguage.BANGLA,
        rows = listOf(
            KeyboardRow(
                rowIndex = 0,
                keys = listOf(
                    charKey("p2_au", "\u0994", "Au"),
                    charKey("p2_ai", "\u0990", "Ai"),
                    charKey("p2_aa", "\u0986", "Aa"),
                    charKey("p2_ii", "\u0988", "Ii"),
                    charKey("p2_uu", "\u098A", "Uu"),
                    charKey("p2_bha", "\u09AD", "Bha"),
                    charKey("p2_nga", "\u0999", "Nga", listOf(alt("\u0999\u09CD\u0995"), alt("\u0999\u09CD\u0997"))),
                    charKey("p2_gha", "\u0998", "Gha"),
                    charKey("p2_dha", "\u09A7", "Dha"),
                    charKey("p2_jha", "\u099D", "Jha"),
                    charKey("p2_ddha", "\u09A2", "Ddha", listOf(alt("\u09DD")))
                )
            ),
            KeyboardRow(
                rowIndex = 1,
                keys = listOf(
                    charKey("p2_o", "\u0993", "O"),
                    charKey("p2_e", "\u098F", "E"),
                    charKey("p2_a", "\u0985", "A"),
                    charKey("p2_i", "\u0987", "I"),
                    charKey("p2_u", "\u0989", "U"),
                    charKey("p2_pha", "\u09AB", "Pha"),
                    markKey("p2_r_sign", "\u09C3", "Vocalic R sign", listOf(alt("\u098B"))),
                    charKey("p2_kha", "\u0996", "Kha"),
                    charKey("p2_tha", "\u09A5", "Tha"),
                    charKey("p2_cha", "\u099B", "Cha"),
                    charKey("p2_ttha", "\u09A0", "Ttha")
                )
            ),
            KeyboardRow(
                rowIndex = 2,
                keys = listOf(
                    shiftKey("p2_shift", targetPage = KeyboardPage.BANGLA_PAGE_1, active = true),
                    markKey("p2_candrabindu", "\u0981", "Candrabindu"),
                    charKey("p2_nya", "\u099E", "Nya", listOf(alt("\u099E\u09CD\u099A"), alt("\u099E\u09CD\u099C"))),
                    charKey("p2_nna", "\u09A3", "Nna", listOf(alt("\u09A3\u09CD\u09A1"))),
                    charKey("p2_kssa", "\u0995\u09CD\u09B7", "Kssa"),
                    charKey("p2_ssa", "\u09B7", "Ssa", listOf(alt("\u09B7\u09CD\u099F"), alt("\u09B7\u09CD\u09A0"))),
                    charKey("p2_rr", "\u098B", "Vocalic R"),
                    charKey("p2_yya", "\u09DF", "Yya"),
                    charKey("p2_khanda_ta", "\u09CE", "Khanda Ta"),
                    backspaceKey("p2_backspace")
                )
            ),
            bottomRow(
                switchId = "p2_to_123",
                switchLabel = "\u09E7\u09E8\u09E9",
                targetPage = KeyboardPage.BANGLA_PAGE_3
            )
        )
    )

    // PAGE 3 — Exact Reference Image 3 (Bengali Numbers & Punctuation)
    // Row 1 (10 keys): ১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯ ০
    // Row 2 (10 keys): - / ঃ ৲ ় ( ) ৻ @ "
    // Row 3 (8 keys):  #+= । ॥ . , ? ! [Backspace]
    // Row 4 (4 keys):  ক [Emoji] [Space (ক)] [Enter]
    val page3: KeyboardLayoutSpec = KeyboardLayoutSpec(
        page = KeyboardPage.BANGLA_PAGE_3,
        language = KeyboardLanguage.BANGLA,
        rows = listOf(
            KeyboardRow(
                rowIndex = 0,
                keys = listOf(
                    charKey("p3_1", "\u09E7", "Bangla 1", listOf(alt("1"))),
                    charKey("p3_2", "\u09E8", "Bangla 2", listOf(alt("2"))),
                    charKey("p3_3", "\u09E9", "Bangla 3", listOf(alt("3"))),
                    charKey("p3_4", "\u09EA", "Bangla 4", listOf(alt("4"))),
                    charKey("p3_5", "\u09EB", "Bangla 5", listOf(alt("5"))),
                    charKey("p3_6", "\u09EC", "Bangla 6", listOf(alt("6"))),
                    charKey("p3_7", "\u09ED", "Bangla 7", listOf(alt("7"))),
                    charKey("p3_8", "\u09EE", "Bangla 8", listOf(alt("8"))),
                    charKey("p3_9", "\u09EF", "Bangla 9", listOf(alt("9"))),
                    charKey("p3_0", "\u09E6", "Bangla 0", listOf(alt("0")))
                )
            ),
            KeyboardRow(
                rowIndex = 1,
                keys = listOf(
                    charKey("p3_hyphen", "-", "Hyphen", listOf(alt("–"), alt("—"))),
                    charKey("p3_slash", "/", "Slash"),
                    markKey("p3_visarga", "\u0983", "Visarga"),
                    charKey("p3_rupee_mark", "\u09F2", "Bengali Rupee Mark", listOf(alt("\u09F3"), alt("₹"))),
                    markKey("p3_nukta", "\u09BC", "Nukta"),
                    charKey("p3_lparen", "(", "Left parenthesis"),
                    charKey("p3_rparen", ")", "Right parenthesis"),
                    charKey("p3_ganda", "\u09FB", "Bengali Ganda Mark", listOf(alt("\u09F3"), alt("\u09F9"))),
                    charKey("p3_at", "@", "At sign"),
                    charKey("p3_quote", "\"", "Double quote", listOf(alt("“"), alt("”")))
                )
            ),
            KeyboardRow(
                rowIndex = 2,
                keys = listOf(
                    pageSwitchKey("p3_to_sym", "#+=", KeyboardPage.BANGLA_PAGE_4, weight = 1.45f, contentDesc = "Extended symbols"),
                    charKey("p3_dari", "\u0964", "Dari", weight = 1.18f),
                    charKey("p3_double_dari", "\u0965", "Double Dari", weight = 1.18f),
                    charKey("p3_period", ".", "Period", weight = 1.18f, alternates = listOf(alt("…"))),
                    charKey("p3_comma", ",", "Comma", weight = 1.18f),
                    charKey("p3_question", "?", "Question mark", weight = 1.18f),
                    charKey("p3_exclaim", "!", "Exclamation mark", weight = 1.18f),
                    backspaceKey("p3_backspace", weight = 1.45f)
                )
            ),
            bottomRow(
                switchId = "p3_to_ka",
                switchLabel = "\u0995",
                targetPage = KeyboardPage.BANGLA_PAGE_1
            )
        )
    )

    // PAGE 4 — Exact Reference Image 4 (Extended Symbols)
    // Row 1 (10 keys): [ ] { } # % ^ * + =
    // Row 2 (10 keys): _ \ & ~ < > $ € ¥ •
    // Row 3 (8 keys):  ১২৩ । ॥ . : ; ' [Backspace]
    // Row 4 (4 keys):  ক [Emoji] [Space (ক)] [Enter]
    val page4: KeyboardLayoutSpec = KeyboardLayoutSpec(
        page = KeyboardPage.BANGLA_PAGE_4,
        language = KeyboardLanguage.BANGLA,
        rows = listOf(
            KeyboardRow(
                rowIndex = 0,
                keys = listOf(
                    charKey("p4_lbracket", "[", "Left bracket"),
                    charKey("p4_rbracket", "]", "Right bracket"),
                    charKey("p4_lbrace", "{", "Left brace"),
                    charKey("p4_rbrace", "}", "Right brace"),
                    charKey("p4_hash", "#", "Hash"),
                    charKey("p4_percent", "%", "Percent", listOf(alt("‰"))),
                    charKey("p4_caret", "^", "Caret"),
                    charKey("p4_asterisk", "*", "Asterisk", listOf(alt("×"))),
                    charKey("p4_plus", "+", "Plus", listOf(alt("±"))),
                    charKey("p4_equals", "=", "Equals", listOf(alt("≠"), alt("≈")))
                )
            ),
            KeyboardRow(
                rowIndex = 1,
                keys = listOf(
                    charKey("p4_underscore", "_", "Underscore"),
                    charKey("p4_backslash", "\\", "Backslash", listOf(alt("|"))),
                    charKey("p4_amp", "&", "Ampersand"),
                    charKey("p4_tilde", "~", "Tilde"),
                    charKey("p4_lt", "<", "Less than", listOf(alt("≤"))),
                    charKey("p4_gt", ">", "Greater than", listOf(alt("≥"))),
                    charKey("p4_dollar", "$", "Dollar", listOf(alt("\u09F3"), alt("£"))),
                    charKey("p4_euro", "€", "Euro"),
                    charKey("p4_yen", "¥", "Yen"),
                    charKey("p4_bullet", "\u2022", "Bullet", listOf(alt("°")))
                )
            ),
            KeyboardRow(
                rowIndex = 2,
                keys = listOf(
                    pageSwitchKey("p4_to_123", "\u09E7\u09E8\u09E9", KeyboardPage.BANGLA_PAGE_3, weight = 1.45f, contentDesc = "Bengali numbers"),
                    charKey("p4_dari", "\u0964", "Dari", weight = 1.18f),
                    charKey("p4_double_dari", "\u0965", "Double Dari", weight = 1.18f),
                    charKey("p4_period", ".", "Period", weight = 1.18f),
                    charKey("p4_colon", ":", "Colon", weight = 1.18f),
                    charKey("p4_semicolon", ";", "Semicolon", weight = 1.18f),
                    charKey("p4_apostrophe", "'", "Apostrophe", weight = 1.18f, alternates = listOf(alt("‘"), alt("’"))),
                    backspaceKey("p4_backspace", weight = 1.45f)
                )
            ),
            bottomRow(
                switchId = "p4_to_ka",
                switchLabel = "\u0995",
                targetPage = KeyboardPage.BANGLA_PAGE_1
            )
        )
    )

    fun forPage(page: KeyboardPage, includeNumberRow: Boolean = false): KeyboardLayoutSpec {
        val base = when (page) {
            KeyboardPage.BANGLA_PAGE_1 -> page1
            KeyboardPage.BANGLA_PAGE_2 -> page2
            KeyboardPage.BANGLA_PAGE_3 -> page3
            KeyboardPage.BANGLA_PAGE_4 -> page4
            else -> page1
        }
        return if (includeNumberRow && (page == KeyboardPage.BANGLA_PAGE_1 || page == KeyboardPage.BANGLA_PAGE_2)) {
            base.copy(rows = listOf(numberRow) + base.rows)
        } else {
            base
        }
    }

    private fun alt(display: String, commit: String = display): AlternateKey =
        AlternateKey(displayLabel = display, commitText = commit)

    private fun charKey(
        id: String,
        char: String,
        contentDesc: String = char,
        alternates: List<AlternateKey> = emptyList(),
        weight: Float = 1f
    ): KeySpec = KeySpec(
        id = id,
        displayLabel = char,
        commitText = char,
        action = KeyAction.CHARACTER,
        weight = weight,
        alternates = alternates,
        contentDescription = contentDesc
    )

    private fun markKey(
        id: String,
        mark: String,
        contentDesc: String,
        alternates: List<AlternateKey> = emptyList()
    ): KeySpec = KeySpec(
        id = id,
        displayLabel = dotted(mark),
        commitText = mark,
        action = KeyAction.CHARACTER,
        weight = 1f,
        alternates = alternates,
        contentDescription = contentDesc
    )

    private fun shiftKey(id: String, targetPage: KeyboardPage, active: Boolean): KeySpec = KeySpec(
        id = id,
        displayLabel = "",
        action = KeyAction.SHIFT,
        targetPage = targetPage,
        weight = 1.5f,
        isSpecial = true,
        isShiftActive = active,
        contentDescription = if (active) "Shift active" else "Shift"
    )

    private fun backspaceKey(id: String, weight: Float = 1.5f): KeySpec = KeySpec(
        id = id,
        displayLabel = "",
        action = KeyAction.BACKSPACE,
        weight = weight,
        isSpecial = true,
        contentDescription = "Backspace"
    )

    private fun pageSwitchKey(
        id: String,
        label: String,
        targetPage: KeyboardPage,
        weight: Float = 1.2f,
        contentDesc: String = label
    ): KeySpec = KeySpec(
        id = id,
        displayLabel = label,
        action = KeyAction.SWITCH_PAGE,
        targetPage = targetPage,
        weight = weight,
        isSpecial = true,
        contentDescription = contentDesc
    )

    private fun bottomRow(
        switchId: String,
        switchLabel: String,
        targetPage: KeyboardPage
    ): KeyboardRow = KeyboardRow(
        rowIndex = 3,
        keys = listOf(
            pageSwitchKey(switchId, switchLabel, targetPage, weight = 1.25f, contentDesc = "Switch keyboard symbols"),
            KeySpec(
                id = "${switchId}_emoji",
                displayLabel = "",
                action = KeyAction.EMOJI,
                weight = 1.15f,
                isSpecial = true,
                contentDescription = "Emoji keyboard"
            ),
            KeySpec(
                id = "${switchId}_space",
                displayLabel = "",
                commitText = " ",
                action = KeyAction.SPACE,
                weight = 5.3f,
                isSpecial = false,
                cornerBadge = "\u0995",
                contentDescription = "Space"
            ),
            KeySpec(
                id = "${switchId}_enter",
                displayLabel = "",
                commitText = "\n",
                action = KeyAction.ENTER,
                weight = 2.3f,
                isSpecial = true,
                contentDescription = "Enter"
            )
        )
    )
}
