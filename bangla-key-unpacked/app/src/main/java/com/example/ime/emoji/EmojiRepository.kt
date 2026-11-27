package com.example.ime.emoji

import android.content.Context
import android.content.SharedPreferences

enum class EmojiCategory(val label: String, val icon: String) {
    RECENT("Recent", "🕒"),
    SMILEYS("Smileys", "😀"),
    GESTURES("People", "👍"),
    HEARTS("Hearts", "❤️"),
    NATURE("Nature", "🌿"),
    FOOD("Food", "☕"),
    OBJECTS("Objects", "🎉"),
    FLAGS("Flags", "🇧🇩")
}

data class EmojiEntry(
    val glyph: String,
    val category: EmojiCategory,
    val keywords: String
)

class EmojiRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getRecent(): List<EmojiEntry> {
        val raw = prefs.getString(KEY_RECENT, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }.map { glyph ->
            ALL_EMOJIS.find { it.glyph == glyph } ?: EmojiEntry(glyph, EmojiCategory.RECENT, "recent")
        }
    }

    fun recordUsage(glyph: String) {
        val current = getRecent().map { it.glyph }.toMutableList()
        current.remove(glyph)
        current.add(0, glyph)
        val trimmed = current.take(24)
        prefs.edit().putString(KEY_RECENT, trimmed.joinToString("|")).apply()
    }

    fun getByCategory(category: EmojiCategory): List<EmojiEntry> {
        if (category == EmojiCategory.RECENT) {
            val recent = getRecent()
            return if (recent.isNotEmpty()) recent else ALL_EMOJIS.take(18)
        }
        return ALL_EMOJIS.filter { it.category == category }
    }

    fun search(query: String): List<EmojiEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return ALL_EMOJIS
        return ALL_EMOJIS.filter { entry ->
            entry.keywords.contains(q, ignoreCase = true) || entry.glyph == q
        }
    }

    companion object {
        private const val PREFS_NAME = "bangla_keyboard_emoji"
        private const val KEY_RECENT = "recent_emojis"

        val ALL_EMOJIS: List<EmojiEntry> = listOf(
            // Smileys
            EmojiEntry("😀", EmojiCategory.SMILEYS, "grin smile happy হাসি খুশি"),
            EmojiEntry("😃", EmojiCategory.SMILEYS, "smile happy joy হাসি আনন্দ"),
            EmojiEntry("😄", EmojiCategory.SMILEYS, "laugh smile happy হাসি"),
            EmojiEntry("😁", EmojiCategory.SMILEYS, "grin teeth happy"),
            EmojiEntry("😆", EmojiCategory.SMILEYS, "laugh haha lol হাসি"),
            EmojiEntry("😅", EmojiCategory.SMILEYS, "sweat smile nervous"),
            EmojiEntry("🤣", EmojiCategory.SMILEYS, "rofl laugh funny হাসি মজা"),
            EmojiEntry("😂", EmojiCategory.SMILEYS, "joy tears laugh funny হাসি"),
            EmojiEntry("🙂", EmojiCategory.SMILEYS, "slight smile"),
            EmojiEntry("🙃", EmojiCategory.SMILEYS, "upside down silly"),
            EmojiEntry("😉", EmojiCategory.SMILEYS, "wink"),
            EmojiEntry("😊", EmojiCategory.SMILEYS, "blush smile warm মিষ্টি"),
            EmojiEntry("😇", EmojiCategory.SMILEYS, "angel innocent"),
            EmojiEntry("🥰", EmojiCategory.SMILEYS, "love hearts adore ভালোবাসা"),
            EmojiEntry("😍", EmojiCategory.SMILEYS, "heart eyes love ভালোবাসা"),
            EmojiEntry("🤩", EmojiCategory.SMILEYS, "star struck excited"),
            EmojiEntry("😘", EmojiCategory.SMILEYS, "kiss love চুমু"),
            EmojiEntry("😋", EmojiCategory.SMILEYS, "yummy delicious মজা"),
            EmojiEntry("😜", EmojiCategory.SMILEYS, "wink tongue crazy"),
            EmojiEntry("🤔", EmojiCategory.SMILEYS, "think thinking ভাবা"),
            EmojiEntry("🤨", EmojiCategory.SMILEYS, "skeptical raised eyebrow"),
            EmojiEntry("😐", EmojiCategory.SMILEYS, "neutral straight face"),
            EmojiEntry("😑", EmojiCategory.SMILEYS, "expressionless"),
            EmojiEntry("🙄", EmojiCategory.SMILEYS, "eye roll"),
            EmojiEntry("😏", EmojiCategory.SMILEYS, "smirk"),
            EmojiEntry("😌", EmojiCategory.SMILEYS, "relieved peaceful"),
            EmojiEntry("😔", EmojiCategory.SMILEYS, "sad pensive মন খারাপ"),
            EmojiEntry("😪", EmojiCategory.SMILEYS, "sleepy tired ঘুম"),
            EmojiEntry("😴", EmojiCategory.SMILEYS, "sleep zzz ঘুম"),
            EmojiEntry("😷", EmojiCategory.SMILEYS, "mask sick"),
            EmojiEntry("🤒", EmojiCategory.SMILEYS, "sick fever"),
            EmojiEntry("😎", EmojiCategory.SMILEYS, "cool sunglasses"),
            EmojiEntry("🥳", EmojiCategory.SMILEYS, "party celebrate জন্মদিন উৎসব"),
            EmojiEntry("😢", EmojiCategory.SMILEYS, "cry sad কান্না দুঃখ"),
            EmojiEntry("😭", EmojiCategory.SMILEYS, "sob cry loud কান্না"),
            EmojiEntry("😤", EmojiCategory.SMILEYS, "angry huff রাগ"),
            EmojiEntry("😡", EmojiCategory.SMILEYS, "angry mad রাগ"),
            EmojiEntry("😱", EmojiCategory.SMILEYS, "shock scream ভয়"),
            EmojiEntry("😳", EmojiCategory.SMILEYS, "flushed surprised"),
            EmojiEntry("🥺", EmojiCategory.SMILEYS, "pleading puppy eyes"),
            EmojiEntry("🥹", EmojiCategory.SMILEYS, "holding back tears"),
            EmojiEntry("🫡", EmojiCategory.SMILEYS, "salute respect"),

            // Gestures
            EmojiEntry("👍", EmojiCategory.GESTURES, "thumbs up like good ঠিক ভালো"),
            EmojiEntry("👎", EmojiCategory.GESTURES, "thumbs down dislike খারাপ"),
            EmojiEntry("👌", EmojiCategory.GESTURES, "ok perfect দারুণ"),
            EmojiEntry("✌️", EmojiCategory.GESTURES, "peace victory জয়"),
            EmojiEntry("🤞", EmojiCategory.GESTURES, "crossed fingers luck"),
            EmojiEntry("🤟", EmojiCategory.GESTURES, "love you gesture"),
            EmojiEntry("👏", EmojiCategory.GESTURES, "clap applause তালি সাবাশ"),
            EmojiEntry("🙌", EmojiCategory.GESTURES, "raise hands celebrate"),
            EmojiEntry("🙏", EmojiCategory.GESTURES, "pray please thank namaste ধন্যবাদ দয়া"),
            EmojiEntry("🤝", EmojiCategory.GESTURES, "handshake deal বন্ধুত্ব"),
            EmojiEntry("💪", EmojiCategory.GESTURES, "muscle strong শক্তি"),
            EmojiEntry("👋", EmojiCategory.GESTURES, "wave hello bye সালাম বিদায়"),
            EmojiEntry("🫶", EmojiCategory.GESTURES, "heart hands love ভালোবাসা"),
            EmojiEntry("✍️", EmojiCategory.GESTURES, "write লেখা"),
            EmojiEntry("👀", EmojiCategory.GESTURES, "eyes look দেখা"),

            // Hearts & Emotions
            EmojiEntry("❤️", EmojiCategory.HEARTS, "red heart love ভালোবাসা মন"),
            EmojiEntry("🧡", EmojiCategory.HEARTS, "orange heart love"),
            EmojiEntry("💛", EmojiCategory.HEARTS, "yellow heart love"),
            EmojiEntry("💚", EmojiCategory.HEARTS, "green heart love সবুজ"),
            EmojiEntry("💙", EmojiCategory.HEARTS, "blue heart love নীল"),
            EmojiEntry("💜", EmojiCategory.HEARTS, "purple heart love"),
            EmojiEntry("🖤", EmojiCategory.HEARTS, "black heart"),
            EmojiEntry("🤍", EmojiCategory.HEARTS, "white heart"),
            EmojiEntry("💖", EmojiCategory.HEARTS, "sparkling heart"),
            EmojiEntry("💘", EmojiCategory.HEARTS, "cupid heart"),
            EmojiEntry("💝", EmojiCategory.HEARTS, "gift heart"),
            EmojiEntry("💔", EmojiCategory.HEARTS, "broken heart দুঃখ"),
            EmojiEntry("🔥", EmojiCategory.HEARTS, "fire hot lit আগুন দারুণ"),
            EmojiEntry("✨", EmojiCategory.HEARTS, "sparkles magic shine সুন্দর"),
            EmojiEntry("⭐", EmojiCategory.HEARTS, "star তারা"),
            EmojiEntry("💯", EmojiCategory.HEARTS, "100 perfect"),

            // Nature
            EmojiEntry("🌹", EmojiCategory.NATURE, "rose flower গোলাপ ফুল"),
            EmojiEntry("🌸", EmojiCategory.NATURE, "blossom flower ফুল"),
            EmojiEntry("🌺", EmojiCategory.NATURE, "hibiscus flower জবা ফুল"),
            EmojiEntry("🌻", EmojiCategory.NATURE, "sunflower সূর্যমুখী"),
            EmojiEntry("🌿", EmojiCategory.NATURE, "leaf green পাতা"),
            EmojiEntry("🌳", EmojiCategory.NATURE, "tree গাছ"),
            EmojiEntry("☀️", EmojiCategory.NATURE, "sun sunny রোদ সূর্য"),
            EmojiEntry("🌙", EmojiCategory.NATURE, "moon night চাঁদ রাত ঈদ"),
            EmojiEntry("🌧️", EmojiCategory.NATURE, "rain বৃষ্টি"),
            EmojiEntry("🌈", EmojiCategory.NATURE, "rainbow রংধনু"),
            EmojiEntry("🐱", EmojiCategory.NATURE, "cat বিড়াল"),
            EmojiEntry("🐶", EmojiCategory.NATURE, "dog কুকুর"),
            EmojiEntry("🐯", EmojiCategory.NATURE, "tiger royal bengal বাঘ"),
            EmojiEntry("🕊️", EmojiCategory.NATURE, "dove peace পাখি"),
            EmojiEntry("🦋", EmojiCategory.NATURE, "butterfly প্রজাপতি"),

            // Food & Drink
            EmojiEntry("☕", EmojiCategory.FOOD, "tea coffee চা কফি"),
            EmojiEntry("🍚", EmojiCategory.FOOD, "rice ভাত"),
            EmojiEntry("🍛", EmojiCategory.FOOD, "curry food খাবার"),
            EmojiEntry("🍗", EmojiCategory.FOOD, "chicken মাংস"),
            EmojiEntry("🐟", EmojiCategory.FOOD, "fish মাছ ইলিশ"),
            EmojiEntry("🥭", EmojiCategory.FOOD, "mango আম"),
            EmojiEntry("🍌", EmojiCategory.FOOD, "banana কলা"),
            EmojiEntry("🍎", EmojiCategory.FOOD, "apple আপেল"),
            EmojiEntry("🍰", EmojiCategory.FOOD, "cake birthday কেক জন্মদিন"),
            EmojiEntry("🍫", EmojiCategory.FOOD, "chocolate"),
            EmojiEntry("🍕", EmojiCategory.FOOD, "pizza"),
            EmojiEntry("🍔", EmojiCategory.FOOD, "burger"),
            EmojiEntry("🥤", EmojiCategory.FOOD, "drink juice"),
            EmojiEntry("💧", EmojiCategory.FOOD, "water drop পানি"),

            // Objects & Symbols
            EmojiEntry("🎉", EmojiCategory.OBJECTS, "party confetti celebration উৎসব অভিনন্দন"),
            EmojiEntry("🎂", EmojiCategory.OBJECTS, "birthday cake জন্মদিন"),
            EmojiEntry("🎁", EmojiCategory.OBJECTS, "gift present উপহার"),
            EmojiEntry("📱", EmojiCategory.OBJECTS, "phone mobile ফোন"),
            EmojiEntry("💻", EmojiCategory.OBJECTS, "laptop computer কম্পিউটার"),
            EmojiEntry("📚", EmojiCategory.OBJECTS, "books study বই পড়া"),
            EmojiEntry("✏️", EmojiCategory.OBJECTS, "pencil কলম লেখা"),
            EmojiEntry("🎵", EmojiCategory.OBJECTS, "music song গান"),
            EmojiEntry("🏏", EmojiCategory.OBJECTS, "cricket bat ball ক্রিকেট"),
            EmojiEntry("⚽", EmojiCategory.OBJECTS, "football soccer ফুটবল"),
            EmojiEntry("🕌", EmojiCategory.OBJECTS, "mosque eid মসজিদ ঈদ"),
            EmojiEntry("🛕", EmojiCategory.OBJECTS, "temple mandir মন্দির"),
            EmojiEntry("🚗", EmojiCategory.OBJECTS, "car গাড়ি"),
            EmojiEntry("✈️", EmojiCategory.OBJECTS, "airplane travel বিমান"),
            EmojiEntry("✅", EmojiCategory.OBJECTS, "check done yes ঠিক"),
            EmojiEntry("❌", EmojiCategory.OBJECTS, "cross no cancel ভুল না"),
            EmojiEntry("⚠️", EmojiCategory.OBJECTS, "warning alert"),

            // Flags
            EmojiEntry("🇧🇩", EmojiCategory.FLAGS, "bangladesh bd flag বাংলাদেশ"),
            EmojiEntry("🇮🇳", EmojiCategory.FLAGS, "india in flag ভারত"),
            EmojiEntry("🇺🇸", EmojiCategory.FLAGS, "usa us america flag"),
            EmojiEntry("🇬🇧", EmojiCategory.FLAGS, "uk gb britain flag"),
            EmojiEntry("🇨🇦", EmojiCategory.FLAGS, "canada flag"),
            EmojiEntry("🇸🇦", EmojiCategory.FLAGS, "saudi arabia flag"),
            EmojiEntry("🇦🇪", EmojiCategory.FLAGS, "uae dubai flag"),
            EmojiEntry("🇲🇾", EmojiCategory.FLAGS, "malaysia flag"),
            EmojiEntry("🇸🇬", EmojiCategory.FLAGS, "singapore flag"),
            EmojiEntry("🇯🇵", EmojiCategory.FLAGS, "japan flag")
        )
    }
}
