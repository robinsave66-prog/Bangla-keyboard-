package com.example.ime.engine

import android.text.InputType
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection

/**
 * Handles Bengali Unicode and English text insertion, cursor-aware word extraction,
 * combining-character / surrogate-safe deletion, and privacy-sensitive field detection.
 */
object TextInputProcessor {

    private val BANGLA_RANGE = '\u0980'..'\u09FF'

    fun isPasswordField(editorInfo: EditorInfo?): Boolean {
        if (editorInfo == null) return false
        val inputType = editorInfo.inputType
        val klass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (klass) {
            InputType.TYPE_CLASS_TEXT -> variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    fun isNoSuggestionsField(editorInfo: EditorInfo?): Boolean {
        if (editorInfo == null) return false
        if (isPasswordField(editorInfo)) return true
        return (editorInfo.inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS) != 0
    }

    fun commitText(ic: InputConnection?, text: String) {
        if (ic == null || text.isEmpty()) return
        ic.commitText(text, 1)
    }

    /**
     * Cursor-aware backspace:
     * - Deletes selected text first if a selection is active.
     * - Safely deletes full UTF-16 surrogate pairs (e.g., emojis) without leaving broken surrogates.
     * - Deletes one Bengali/Latin Unicode code unit at a time so combining marks, kar signs,
     *   and virama conjuncts can be edited step-by-step naturally.
     */
    fun performBackspace(ic: InputConnection?) {
        if (ic == null) return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
            return
        }

        val before = ic.getTextBeforeCursor(4, 0)
        if (before.isNullOrEmpty()) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DEL))
            return
        }

        val lastIndex = before.length
        val codePoint = Character.codePointBefore(before, lastIndex)
        val charCount = Character.charCount(codePoint)
        ic.deleteSurroundingText(charCount, 0)
    }

    /**
     * Extracts the active word token immediately preceding the cursor for suggestions & autocorrect.
     */
    fun extractCurrentWord(ic: InputConnection?): String {
        if (ic == null) return ""
        val before = ic.getTextBeforeCursor(48, 0)?.toString() ?: return ""
        if (before.isEmpty()) return ""
        val sb = StringBuilder()
        for (i in before.length - 1 downTo 0) {
            val ch = before[i]
            if (isWordChar(ch)) {
                sb.append(ch)
            } else {
                break
            }
        }
        return sb.reverse().toString()
    }

    /**
     * Replaces the word immediately before the cursor with [replacement] + optional trailing space.
     */
    fun replaceCurrentWord(ic: InputConnection?, replacement: String, appendSpace: Boolean) {
        if (ic == null) return
        val current = extractCurrentWord(ic)
        ic.beginBatchEdit()
        try {
            if (current.isNotEmpty()) {
                ic.deleteSurroundingText(current.length, 0)
            }
            val finalText = if (appendSpace) "$replacement " else replacement
            ic.commitText(finalText, 1)
        } finally {
            ic.endBatchEdit()
        }
    }

    fun shouldAutoCapitalizeEnglish(ic: InputConnection?, editorInfo: EditorInfo?): Boolean {
        if (ic == null || isPasswordField(editorInfo)) return false
        val before = ic.getTextBeforeCursor(32, 0)?.toString() ?: return true
        if (before.isEmpty()) return true
        val trimmed = before.trimEnd(' ', '\t')
        if (trimmed.isEmpty()) return true
        val last = trimmed.last()
        return last == '.' || last == '!' || last == '?' || last == '\n'
    }

    fun performEnter(ic: InputConnection?, editorInfo: EditorInfo?) {
        if (ic == null) return
        val imeAction = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val hasMultiLine = (editorInfo?.inputType ?: 0) and InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0
        if (!hasMultiLine && imeAction != EditorInfo.IME_ACTION_NONE &&
            imeAction != EditorInfo.IME_ACTION_UNSPECIFIED
        ) {
            val handled = ic.performEditorAction(imeAction)
            if (handled) return
        }
        ic.commitText("\n", 1)
    }

    private fun isWordChar(ch: Char): Boolean {
        return ch in BANGLA_RANGE ||
            ch in 'a'..'z' ||
            ch in 'A'..'Z' ||
            ch == '\'' ||
            ch == '\u200C' ||
            ch == '\u200D'
    }
}
