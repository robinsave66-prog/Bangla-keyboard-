package com.example.ime.layout

object EnglishLayouts {

    val numberRow: KeyboardRow = KeyboardRow(
        rowIndex = -1,
        keys = ('1'..'9').map { ch ->
            charKey("en_num_$ch", ch.toString())
        } + charKey("en_num_0", "0")
    )

    private fun lowerAlphaLayout(
        page: KeyboardPage,
        upper: Boolean,
        caps: Boolean
    ): KeyboardLayoutSpec {
        fun letter(ch: String, alts: List<String> = emptyList()): KeySpec {
            val resolved = if (upper || caps) ch.uppercase() else ch.lowercase()
            return KeySpec(
                id = "en_${page.name}_$ch",
                displayLabel = resolved,
                commitText = resolved,
                action = KeyAction.CHARACTER,
                weight = 1f,
                alternates = alts.map { a ->
                    val resolvedAlt = if (upper || caps) a.uppercase() else a
                    AlternateKey(resolvedAlt, resolvedAlt)
                },
                contentDescription = resolved
            )
        }

        val shiftTarget = if (upper || caps) KeyboardPage.ENGLISH_LOWER else KeyboardPage.ENGLISH_UPPER
        val row1 = KeyboardRow(
            rowIndex = 0,
            keys = listOf(
                letter("q", listOf("1")),
                letter("w", listOf("2")),
                letter("e", listOf("3", "è", "é", "ê", "ë")),
                letter("r", listOf("4")),
                letter("t", listOf("5")),
                letter("y", listOf("6", "ý")),
                letter("u", listOf("7", "ù", "ú", "û", "ü")),
                letter("i", listOf("8", "ì", "í", "î", "ï")),
                letter("o", listOf("9", "ò", "ó", "ô", "ö")),
                letter("p", listOf("0"))
            )
        )
        val row2 = KeyboardRow(
            rowIndex = 1,
            keys = listOf(
                letter("a", listOf("@", "à", "á", "â", "ä", "æ")),
                letter("s", listOf("$", "ß", "ś", "š")),
                letter("d", listOf("ð")),
                letter("f"),
                letter("g"),
                letter("h"),
                letter("j"),
                letter("k"),
                letter("l", listOf("ł"))
            )
        )
        val row3 = KeyboardRow(
            rowIndex = 2,
            keys = listOf(
                KeySpec(
                    id = "en_shift",
                    displayLabel = "",
                    action = KeyAction.SHIFT,
                    targetPage = shiftTarget,
                    weight = 1.45f,
                    isSpecial = true,
                    isShiftActive = upper || caps,
                    isCapsLocked = caps,
                    contentDescription = if (caps) "Caps lock on" else if (upper) "Shift active" else "Shift"
                ),
                letter("z"),
                letter("x"),
                letter("c", listOf("ç", "ć", "č")),
                letter("v"),
                letter("b"),
                letter("n", listOf("ñ", "ń")),
                letter("m"),
                KeySpec(
                    id = "en_backspace",
                    displayLabel = "",
                    action = KeyAction.BACKSPACE,
                    weight = 1.45f,
                    isSpecial = true,
                    contentDescription = "Backspace"
                )
            )
        )
        return KeyboardLayoutSpec(
            page = page,
            language = KeyboardLanguage.ENGLISH,
            rows = listOf(row1, row2, row3, bottomRow("en_to_123", "123", KeyboardPage.ENGLISH_NUMBERS))
        )
    }

    val lower: KeyboardLayoutSpec = lowerAlphaLayout(KeyboardPage.ENGLISH_LOWER, upper = false, caps = false)
    val upper: KeyboardLayoutSpec = lowerAlphaLayout(KeyboardPage.ENGLISH_UPPER, upper = true, caps = false)
    val caps: KeyboardLayoutSpec = lowerAlphaLayout(KeyboardPage.ENGLISH_CAPS, upper = true, caps = true)

    val numbers: KeyboardLayoutSpec = KeyboardLayoutSpec(
        page = KeyboardPage.ENGLISH_NUMBERS,
        language = KeyboardLanguage.ENGLISH,
        rows = listOf(
            KeyboardRow(
                rowIndex = 0,
                keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map {
                    charKey("en_n_$it", it)
                }
            ),
            KeyboardRow(
                rowIndex = 1,
                keys = listOf(
                    charKey("en_hyphen", "-", listOf("–", "—")),
                    charKey("en_slash", "/"),
                    charKey("en_colon", ":"),
                    charKey("en_semi", ";"),
                    charKey("en_lp", "("),
                    charKey("en_rp", ")"),
                    charKey("en_dollar", "$", listOf("৳", "€", "£", "¥")),
                    charKey("en_amp", "&"),
                    charKey("en_at", "@"),
                    charKey("en_quote", "\"", listOf("“", "”"))
                )
            ),
            KeyboardRow(
                rowIndex = 2,
                keys = listOf(
                    switchKey("en_to_sym", "#+=", KeyboardPage.ENGLISH_SYMBOLS, 1.45f),
                    charKey("en_dot", ".", listOf("…"), 1.25f),
                    charKey("en_comma", ",", weight = 1.25f),
                    charKey("en_q", "?", listOf("¿"), 1.25f),
                    charKey("en_ex", "!", listOf("¡"), 1.25f),
                    charKey("en_apos", "'", listOf("‘", "’"), 1.25f),
                    backspaceKey("en_num_bs", 1.45f)
                )
            ),
            bottomRow("en_num_to_abc", "ABC", KeyboardPage.ENGLISH_LOWER)
        )
    )

    val symbols: KeyboardLayoutSpec = KeyboardLayoutSpec(
        page = KeyboardPage.ENGLISH_SYMBOLS,
        language = KeyboardLanguage.ENGLISH,
        rows = listOf(
            KeyboardRow(
                rowIndex = 0,
                keys = listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "=").map {
                    charKey("en_s_$it", it)
                }
            ),
            KeyboardRow(
                rowIndex = 1,
                keys = listOf("_", "\\", "|", "~", "<", ">", "€", "£", "¥", "•").map {
                    charKey("en_s2_$it", it)
                }
            ),
            KeyboardRow(
                rowIndex = 2,
                keys = listOf(
                    switchKey("en_sym_to_123", "123", KeyboardPage.ENGLISH_NUMBERS, 1.45f),
                    charKey("en_s_dot", ".", weight = 1.25f),
                    charKey("en_s_comma", ",", weight = 1.25f),
                    charKey("en_s_q", "?", weight = 1.25f),
                    charKey("en_s_ex", "!", weight = 1.25f),
                    charKey("en_s_apos", "'", weight = 1.25f),
                    backspaceKey("en_sym_bs", 1.45f)
                )
            ),
            bottomRow("en_sym_to_abc", "ABC", KeyboardPage.ENGLISH_LOWER)
        )
    )

    fun forPage(page: KeyboardPage, includeNumberRow: Boolean = false): KeyboardLayoutSpec {
        val base = when (page) {
            KeyboardPage.ENGLISH_LOWER -> lower
            KeyboardPage.ENGLISH_UPPER -> upper
            KeyboardPage.ENGLISH_CAPS -> caps
            KeyboardPage.ENGLISH_NUMBERS -> numbers
            KeyboardPage.ENGLISH_SYMBOLS -> symbols
            else -> lower
        }
        return if (includeNumberRow && (page == KeyboardPage.ENGLISH_LOWER || page == KeyboardPage.ENGLISH_UPPER || page == KeyboardPage.ENGLISH_CAPS)) {
            base.copy(rows = listOf(numberRow) + base.rows)
        } else {
            base
        }
    }

    private fun charKey(
        id: String,
        ch: String,
        alternates: List<String> = emptyList(),
        weight: Float = 1f
    ): KeySpec = KeySpec(
        id = id,
        displayLabel = ch,
        commitText = ch,
        action = KeyAction.CHARACTER,
        weight = weight,
        alternates = alternates.map { AlternateKey(it, it) },
        contentDescription = ch
    )

    private fun switchKey(id: String, label: String, target: KeyboardPage, weight: Float): KeySpec = KeySpec(
        id = id,
        displayLabel = label,
        action = KeyAction.SWITCH_PAGE,
        targetPage = target,
        weight = weight,
        isSpecial = true,
        contentDescription = label
    )

    private fun backspaceKey(id: String, weight: Float): KeySpec = KeySpec(
        id = id,
        displayLabel = "",
        action = KeyAction.BACKSPACE,
        weight = weight,
        isSpecial = true,
        contentDescription = "Backspace"
    )

    private fun bottomRow(switchId: String, switchLabel: String, target: KeyboardPage): KeyboardRow =
        KeyboardRow(
            rowIndex = 3,
            keys = listOf(
                switchKey(switchId, switchLabel, target, 1.25f),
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
                    cornerBadge = "En",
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
