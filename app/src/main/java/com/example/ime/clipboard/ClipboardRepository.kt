package com.example.ime.clipboard

import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class ClipboardEntry(
    val id: String,
    val text: String,
    val timestampMs: Long,
    val isPinned: Boolean = false
)

/**
 * Local, user-controlled clipboard history store.
 * Captures system clipboard changes only when enabled by the user and never in password fields.
 */
class ClipboardRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val systemClipboard =
        appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager

    private var listener: ClipboardManager.OnPrimaryClipChangedListener? = null
    private var onUpdated: ((List<ClipboardEntry>) -> Unit)? = null

    fun startObserving(
        isCaptureAllowed: () -> Boolean,
        onChanged: (List<ClipboardEntry>) -> Unit
    ) {
        onUpdated = onChanged
        if (listener != null) return
        listener = ClipboardManager.OnPrimaryClipChangedListener {
            if (!isCaptureAllowed()) return@OnPrimaryClipChangedListener
            val clip = systemClipboard?.primaryClip ?: return@OnPrimaryClipChangedListener
            if (clip.itemCount > 0) {
                val text = clip.getItemAt(0).coerceToText(appContext)?.toString()?.trim()
                if (!text.isNullOrEmpty() && text.length <= 2000) {
                    addEntry(text)
                    onUpdated?.invoke(getEntries())
                }
            }
        }
        systemClipboard?.addPrimaryClipChangedListener(listener)
    }

    fun stopObserving() {
        listener?.let { systemClipboard?.removePrimaryClipChangedListener(it) }
        listener = null
        onUpdated = null
    }

    fun getEntries(): List<ClipboardEntry> {
        val raw = prefs.getString(KEY_ENTRIES, "[]") ?: "[]"
        val list = mutableListOf<ClipboardEntry>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    ClipboardEntry(
                        id = obj.optString("id"),
                        text = obj.optString("text"),
                        timestampMs = obj.optLong("ts"),
                        isPinned = obj.optBoolean("pinned", false)
                    )
                )
            }
        } catch (_: Exception) {
            return emptyList()
        }
        return list.sortedWith(compareByDescending<ClipboardEntry> { it.isPinned }.thenByDescending { it.timestampMs })
    }

    fun addEntry(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val existing = getEntries().toMutableList()
        val matchingPinned = existing.find { it.text == clean }?.isPinned ?: false
        existing.removeAll { it.text == clean }
        existing.add(
            0,
            ClipboardEntry(
                id = "${System.currentTimeMillis()}_${clean.hashCode()}",
                text = clean,
                timestampMs = System.currentTimeMillis(),
                isPinned = matchingPinned
            )
        )
        val pinned = existing.filter { it.isPinned }
        val unpinned = existing.filter { !it.isPinned }.take(MAX_UNPINNED)
        saveEntries(pinned + unpinned)
    }

    fun togglePin(id: String) {
        val updated = getEntries().map {
            if (it.id == id) it.copy(isPinned = !it.isPinned) else it
        }
        saveEntries(updated)
    }

    fun deleteEntry(id: String) {
        val updated = getEntries().filterNot { it.id == id }
        saveEntries(updated)
    }

    fun clearUnpinnedOrAll(includePinned: Boolean = true) {
        val updated = if (includePinned) emptyList() else getEntries().filter { it.isPinned }
        saveEntries(updated)
    }

    private fun saveEntries(entries: List<ClipboardEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject().apply {
                put("id", entry.id)
                put("text", entry.text)
                put("ts", entry.timestampMs)
                put("pinned", entry.isPinned)
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "bangla_keyboard_clipboard"
        private const val KEY_ENTRIES = "entries"
        private const val MAX_UNPINNED = 25
    }
}
