package com.example

import com.example.ime.layout.BanglaLayouts
import com.example.ime.layout.EnglishLayouts
import com.example.ime.layout.KeyAction
import com.example.ime.layout.KeyboardPage
import org.junit.Assert.assertEquals
import org.junit.Test

class BanglaLayoutVerificationTest {

    @Test
    fun page1_matchesExactReferenceImage1() {
        val page1 = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_1, includeNumberRow = false)
        assertEquals(4, page1.rows.size)

        // Row 1: ৌ ৈ া ী ূ ব হ গ দ জ ড
        assertEquals(
            listOf("\u09CC", "\u09C8", "\u09BE", "\u09C0", "\u09C2", "ব", "হ", "গ", "দ", "জ", "ড"),
            page1.rows[0].keys.map { it.commitText }
        )
        // Row 2: ো ে ্ ি ু প র ক ত চ ট
        assertEquals(
            listOf("\u09CB", "\u09C7", "\u09CD", "\u09BF", "\u09C1", "প", "র", "ক", "ত", "চ", "ট"),
            page1.rows[1].keys.map { it.commitText }
        )
        // Row 3: [SHIFT] ং ম ন ল স শ য ্য [BACKSPACE]
        val row3 = page1.rows[2].keys
        assertEquals(10, row3.size)
        assertEquals(KeyAction.SHIFT, row3.first().action)
        assertEquals(KeyboardPage.BANGLA_PAGE_2, row3.first().targetPage)
        assertEquals(
            listOf("\u0982", "ম", "ন", "ল", "স", "শ", "য", "\u09CD\u09AF"),
            row3.subList(1, 9).map { it.commitText }
        )
        assertEquals(KeyAction.BACKSPACE, row3.last().action)

        // Row 4: ১২৩ [EMOJI] [SPACE (ক)] [ENTER]
        val row4 = page1.rows[3].keys
        assertEquals(4, row4.size)
        assertEquals("১২৩", row4[0].displayLabel)
        assertEquals(KeyboardPage.BANGLA_PAGE_3, row4[0].targetPage)
        assertEquals(KeyAction.EMOJI, row4[1].action)
        assertEquals(KeyAction.SPACE, row4[2].action)
        assertEquals("ক", row4[2].cornerBadge)
        assertEquals(KeyAction.ENTER, row4[3].action)
    }

    @Test
    fun page2_matchesExactReferenceImage2() {
        val page2 = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_2, includeNumberRow = false)
        assertEquals(4, page2.rows.size)

        // Row 1: ঔ ঐ আ ঈ ঊ ভ ঙ ঘ ধ ঝ ঢ
        assertEquals(
            listOf("ঔ", "ঐ", "আ", "ঈ", "ঊ", "ভ", "ঙ", "ঘ", "ধ", "ঝ", "ঢ"),
            page2.rows[0].keys.map { it.commitText }
        )
        // Row 2: ও এ অ ই উ ফ ৃ খ থ ছ ঠ
        assertEquals(
            listOf("ও", "এ", "অ", "ই", "উ", "ফ", "\u09C3", "খ", "থ", "ছ", "ঠ"),
            page2.rows[1].keys.map { it.commitText }
        )
        // Row 3: [SHIFT_ACTIVE] ঁ ঞ ণ ক্ষ ষ ঋ য় ৎ [BACKSPACE]
        val row3 = page2.rows[2].keys
        assertEquals(10, row3.size)
        assertEquals(KeyAction.SHIFT, row3.first().action)
        assertEquals(true, row3.first().isShiftActive)
        assertEquals(
            listOf("\u0981", "ঞ", "ণ", "ক্ষ", "ষ", "ঋ", "\u09DF", "ৎ"),
            row3.subList(1, 9).map { it.commitText }
        )
        assertEquals(KeyAction.BACKSPACE, row3.last().action)
    }

    @Test
    fun page3_matchesExactReferenceImage3AndNumberOrder() {
        val page3 = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_3, includeNumberRow = false)
        assertEquals(4, page3.rows.size)

        // Row 1 MUST BE: ১ ২ ৩ ৪ ৫ ৬ ৭ ৮ ৯ ০
        assertEquals(
            listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"),
            page3.rows[0].keys.map { it.commitText }
        )
        // Row 2: - / ঃ ৲ ় ( ) ৻ @ "
        assertEquals(
            listOf("-", "/", "\u0983", "\u09F2", "\u09BC", "(", ")", "\u09FB", "@", "\""),
            page3.rows[1].keys.map { it.commitText }
        )
        // Row 3: #+= । ॥ . , ? ! [BACKSPACE]
        val row3 = page3.rows[2].keys
        assertEquals(8, row3.size)
        assertEquals("#+=", row3.first().displayLabel)
        assertEquals(KeyboardPage.BANGLA_PAGE_4, row3.first().targetPage)
        assertEquals(listOf("।", "॥", ".", ",", "?", "!"), row3.subList(1, 7).map { it.commitText })
        assertEquals(KeyAction.BACKSPACE, row3.last().action)

        // Row 4 switch label must be ক
        assertEquals("ক", page3.rows[3].keys[0].displayLabel)
        assertEquals(KeyboardPage.BANGLA_PAGE_1, page3.rows[3].keys[0].targetPage)
    }

    @Test
    fun page4_matchesExactReferenceImage4() {
        val page4 = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_4, includeNumberRow = false)
        assertEquals(4, page4.rows.size)

        // Row 1: [ ] { } # % ^ * + =
        assertEquals(
            listOf("[", "]", "{", "}", "#", "%", "^", "*", "+", "="),
            page4.rows[0].keys.map { it.commitText }
        )
        // Row 2: _ \ & ~ < > $ € ¥ •
        assertEquals(
            listOf("_", "\\", "&", "~", "<", ">", "$", "€", "¥", "•"),
            page4.rows[1].keys.map { it.commitText }
        )
        // Row 3: ১২৩ । ॥ . : ; ' [BACKSPACE]
        val row3 = page4.rows[2].keys
        assertEquals(8, row3.size)
        assertEquals("১২৩", row3.first().displayLabel)
        assertEquals(KeyboardPage.BANGLA_PAGE_3, row3.first().targetPage)
        assertEquals(listOf("।", "॥", ".", ":", ";", "'"), row3.subList(1, 7).map { it.commitText })
        assertEquals(KeyAction.BACKSPACE, row3.last().action)

        // Row 4 switch label must be ক
        assertEquals("ক", page4.rows[3].keys[0].displayLabel)
        assertEquals(KeyboardPage.BANGLA_PAGE_1, page4.rows[3].keys[0].targetPage)
    }

    @Test
    fun optionalNumberRowPrependsOnlyWhenEnabled() {
        val withoutNum = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_1, includeNumberRow = false)
        val withNum = BanglaLayouts.forPage(KeyboardPage.BANGLA_PAGE_1, includeNumberRow = true)
        assertEquals(4, withoutNum.rows.size)
        assertEquals(5, withNum.rows.size)
        assertEquals(listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"), withNum.rows[0].keys.map { it.commitText })
        assertEquals(withoutNum.rows, withNum.rows.drop(1))
    }

    @Test
    fun englishQwertyAndSymbolLayoutsAreComplete() {
        val enLower = EnglishLayouts.forPage(KeyboardPage.ENGLISH_LOWER)
        assertEquals(listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"), enLower.rows[0].keys.map { it.commitText })
        assertEquals(listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"), enLower.rows[1].keys.map { it.commitText })
        assertEquals(listOf("z", "x", "c", "v", "b", "n", "m"), enLower.rows[2].keys.subList(1, 8).map { it.commitText })
    }
}
