package com.example.ime.suggestions

import android.content.Context
import android.content.SharedPreferences
import com.example.ime.layout.KeyboardLanguage
import kotlin.math.min

data class SuggestionResult(
    val candidates: List<String>,
    val autocorrectCandidate: String? = null
)

/**
 * Offline Bengali & English word suggestion and autocorrection engine.
 * Ships comprehensive built-in lexicons and learns user words locally (never on password fields).
 */
class SuggestionEngine(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val userBanglaWords = LinkedHashMap<String, Int>()
    private val userEnglishWords = LinkedHashMap<String, Int>()

    init {
        loadUserWords()
    }

    fun suggest(prefix: String, language: KeyboardLanguage, autocorrectEnabled: Boolean): SuggestionResult {
        if (prefix.isBlank()) {
            return SuggestionResult(
                candidates = if (language == KeyboardLanguage.BANGLA) DEFAULT_BANGLA_SUGGESTIONS else DEFAULT_ENGLISH_SUGGESTIONS,
                autocorrectCandidate = null
            )
        }

        return if (language == KeyboardLanguage.BANGLA) {
            suggestBangla(prefix, autocorrectEnabled)
        } else {
            suggestEnglish(prefix, autocorrectEnabled)
        }
    }

    private fun suggestBangla(prefix: String, autocorrectEnabled: Boolean): SuggestionResult {
        val ranked = LinkedHashMap<String, Int>()

        // 1. User learned words matching prefix
        for ((word, freq) in userBanglaWords) {
            if (word.startsWith(prefix)) {
                ranked[word] = freq + 500
            }
        }

        // 2. Built-in lexicon prefix matches
        for ((idx, word) in BANGLA_WORDS.withIndex()) {
            if (word.startsWith(prefix)) {
                val baseScore = (BANGLA_WORDS.size - idx) + 100
                ranked[word] = (ranked[word] ?: 0) + baseScore
            }
        }

        // 3. Fuzzy / typo matches when prefix matches are sparse
        var autocorrect: String? = null
        if (ranked.size < 3 && prefix.length >= 2) {
            var bestDist = Int.MAX_VALUE
            var bestWord: String? = null
            for (word in BANGLA_WORDS) {
                if (kotlin.math.abs(word.length - prefix.length) <= 2) {
                    val d = levenshtein(prefix, word)
                    if (d in 1..2) {
                        ranked.putIfAbsent(word, 40 - d * 10)
                        if (d < bestDist) {
                            bestDist = d
                            bestWord = word
                        }
                    }
                }
            }
            if (autocorrectEnabled && bestWord != null && bestDist == 1 && !BANGLA_WORD_SET.contains(prefix)) {
                autocorrect = bestWord
            }
        }

        val sorted = ranked.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .filter { it != prefix }
            .take(3)

        val finalList = when {
            sorted.isNotEmpty() -> sorted
            else -> listOf(prefix)
        }

        return SuggestionResult(
            candidates = finalList,
            autocorrectCandidate = autocorrect
        )
    }

    private fun suggestEnglish(prefix: String, autocorrectEnabled: Boolean): SuggestionResult {
        val lowerPrefix = prefix.lowercase()
        val isCapitalized = prefix.firstOrNull()?.isUpperCase() == true
        val isAllCaps = prefix.length > 1 && prefix.all { it.isUpperCase() }

        fun applyCase(word: String): String = when {
            isAllCaps -> word.uppercase()
            isCapitalized -> word.replaceFirstChar { it.uppercase() }
            else -> word
        }

        val ranked = LinkedHashMap<String, Int>()

        for ((word, freq) in userEnglishWords) {
            if (word.lowercase().startsWith(lowerPrefix)) {
                ranked[word.lowercase()] = freq + 500
            }
        }

        for ((idx, word) in ENGLISH_WORDS.withIndex()) {
            if (word.startsWith(lowerPrefix)) {
                val baseScore = (ENGLISH_WORDS.size - idx) + 100
                ranked[word] = (ranked[word] ?: 0) + baseScore
            }
        }

        var autocorrect: String? = null
        // Check common typos directly first
        val directCorrection = ENGLISH_COMMON_TYPOS[lowerPrefix]
        if (directCorrection != null) {
            ranked[directCorrection] = 900
            if (autocorrectEnabled) {
                autocorrect = applyCase(directCorrection)
            }
        }

        if (ranked.size < 3 && lowerPrefix.length >= 2) {
            var bestDist = Int.MAX_VALUE
            var bestWord: String? = null
            for (word in ENGLISH_WORDS) {
                if (kotlin.math.abs(word.length - lowerPrefix.length) <= 2) {
                    val d = levenshtein(lowerPrefix, word)
                    if (d in 1..2) {
                        ranked.putIfAbsent(word, 40 - d * 10)
                        if (d < bestDist) {
                            bestDist = d
                            bestWord = word
                        }
                    }
                }
            }
            if (autocorrectEnabled && autocorrect == null && bestWord != null &&
                bestDist == 1 && !ENGLISH_WORD_SET.contains(lowerPrefix)
            ) {
                autocorrect = applyCase(bestWord)
            }
        }

        val sorted = ranked.entries
            .sortedByDescending { it.value }
            .map { applyCase(it.key) }
            .filter { !it.equals(prefix, ignoreCase = true) }
            .take(3)

        val finalList = if (sorted.isNotEmpty()) sorted else listOf(prefix)
        return SuggestionResult(
            candidates = finalList,
            autocorrectCandidate = autocorrect
        )
    }

    fun learnWord(word: String, language: KeyboardLanguage) {
        val clean = word.trim()
        if (clean.length < 2 || clean.length > 32) return
        if (language == KeyboardLanguage.BANGLA) {
            if (clean.any { it in '\u0980'..'\u09FF' }) {
                userBanglaWords[clean] = (userBanglaWords[clean] ?: 0) + 1
                saveUserWords(KEY_USER_BANGLA, userBanglaWords)
            }
        } else {
            if (clean.all { it in 'a'..'z' || it in 'A'..'Z' || it == '\'' }) {
                val lower = clean.lowercase()
                userEnglishWords[lower] = (userEnglishWords[lower] ?: 0) + 1
                saveUserWords(KEY_USER_ENGLISH, userEnglishWords)
            }
        }
    }

    fun clearLearnedWords() {
        userBanglaWords.clear()
        userEnglishWords.clear()
        prefs.edit().clear().apply()
    }

    private fun loadUserWords() {
        parseWords(prefs.getString(KEY_USER_BANGLA, ""), userBanglaWords)
        parseWords(prefs.getString(KEY_USER_ENGLISH, ""), userEnglishWords)
    }

    private fun parseWords(raw: String?, target: MutableMap<String, Int>) {
        if (raw.isNullOrBlank()) return
        raw.split("\n").forEach { line ->
            val parts = line.split("\t")
            if (parts.size == 2) {
                val count = parts[1].toIntOrNull() ?: 1
                if (parts[0].isNotBlank()) target[parts[0]] = count
            }
        }
    }

    private fun saveUserWords(key: String, map: Map<String, Int>) {
        val serialized = map.entries
            .sortedByDescending { it.value }
            .take(150)
            .joinToString("\n") { "${it.key}\t${it.value}" }
        prefs.edit().putString(key, serialized).apply()
    }

    private fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        val dp = IntArray(n + 1) { it }
        for (i in 1..m) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..n) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = min(min(dp[j] + 1, dp[j - 1] + 1), prev + cost)
                prev = temp
            }
        }
        return dp[n]
    }

    companion object {
        private const val PREFS_NAME = "bangla_keyboard_user_dict"
        private const val KEY_USER_BANGLA = "user_bangla"
        private const val KEY_USER_ENGLISH = "user_english"

        // Matches the default 3 suggestions shown in Reference Images 2, 3, and 4
        val DEFAULT_BANGLA_SUGGESTIONS = listOf("আমি", "সে", "আপনি")
        val DEFAULT_ENGLISH_SUGGESTIONS = listOf("I", "The", "And")

        private val ENGLISH_COMMON_TYPOS = mapOf(
            "teh" to "the",
            "hte" to "the",
            "adn" to "and",
            "nad" to "and",
            "taht" to "that",
            "wiht" to "with",
            "whit" to "with",
            "yuo" to "you",
            "im" to "I'm",
            "dont" to "don't",
            "cant" to "can't",
            "wont" to "won't",
            "didnt" to "didn't",
            "isnt" to "isn't",
            "recieve" to "receive",
            "seperate" to "separate",
            "definately" to "definitely",
            "occured" to "occurred",
            "untill" to "until",
            "wich" to "which",
            "becuase" to "because",
            "thnak" to "thank",
            "helo" to "hello",
            "thnaks" to "thanks",
            "bngla" to "Bangla"
        )

        val BANGLA_WORDS: List<String> = listOf(
            "আমি", "তুমি", "আপনি", "সে", "আমরা", "তোমরা", "তারা", "আপনারা",
            "আমার", "তোমার", "আপনার", "তার", "আমাদের", "তাদের", "এই", "সেই",
            "ওই", "এটা", "ওটা", "সেটা", "কি", "কী", "কেন", "কখন", "কোথায়",
            "কিভাবে", "কেমন", "কে", "কার", "কাকে", "কোন", "কোনো", "কিছু", "সব",
            "সবাই", "সবকিছু", "অনেক", "কম", "বেশি", "ভালো", "খারাপ", "সুন্দর",
            "নতুন", "পুরানো", "বড়", "ছোট", "দ্রুত", "সহজ", "কঠিন", "সঠিক",
            "ভুল", "সত্য", "মিথ্যা", "হ্যাঁ", "না", "নয়", "আছে", "নেই", "ছিল",
            "হবে", "হয়", "হয়েছে", "হয়েছিল", "করছি", "করেছি", "করব", "করতে",
            "করা", "করে", "করেন", "করো", "যাচ্ছি", "গিয়েছি", "যাব", "যেতে",
            "আসছি", "এসেছি", "আসব", "আসতে", "দেখছি", "দেখেছি", "দেখব", "দেখতে",
            "বলছি", "বলেছি", "বলব", "বলতে", "বলেন", "শুনছি", "শুনেছি", "জানি",
            "জানেন", "জানা", "বুঝি", "বুঝেছি", "বুঝতে", "চাই", "চান", "দরকার",
            "পছন্দ", "ভালোবাসি", "ধন্যবাদ", "স্বাগতম", "শুভ", "সকাল", "দুপুর",
            "বিকেল", "সন্ধ্যা", "রাত", "দিন", "আজ", "কাল", "আগামীকাল", "গতকাল",
            "এখন", "তখন", "সবসময়", "কখনো", "আবার", "তারপর", "কিন্তু", "এবং",
            "আর", "অথবা", "যদি", "তবে", "তাই", "কারণ", "জন্য", "সাথে", "কাছে",
            "থেকে", "দিকে", "উপর", "নিচে", "ভিতরে", "বাইরে", "আগে", "পরে",
            "বাংলা", "বাংলাদেশ", "ঢাকা", "কলকাতা", "চট্টগ্রাম", "সিলেট", "রাজশাহী",
            "খুলনা", "বরিশাল", "রংপুর", "ময়মনসিংহ", "কুমিল্লা", "ভাষা", "দেশ",
            "মানুষ", "বন্ধু", "পরিবার", "মা", "বাবা", "ভাই", "বোন", "ছেলে", "মেয়ে",
            "বাড়ি", "ঘর", "স্কুল", "কলেজ", "বিশ্ববিদ্যালয়", "অফিস", "কাজ", "সময়",
            "টাকা", "বই", "খাতা", "কলম", "ফোন", "কম্পিউটার", "ইন্টারনেট", "বার্তা",
            "খবর", "ছবি", "গান", "ভিডিও", "খেলা", "ক্রিকেট", "ফুটবল", "খাবার",
            "পানি", "ভাত", "চা", "কফি", "মাছ", "মাংস", "ফল", "ফুল", "গাছ", "নদী",
            "আকাশ", "বৃষ্টি", "রোদ", "বাতাস", "শীত", "গরম", "বর্ষা", "বসন্ত",
            "প্রথম", "দ্বিতীয়", "তৃতীয়", "শেষ", "শুরু", "মাঝে", "এক", "দুই", "তিন",
            "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ", "শত", "হাজার", "লক্ষ",
            "কথা", "মন", "প্রাণ", "চোখ", "হাত", "পা", "মাথা", "মুখ", "হাসি", "কান্না",
            "আনন্দ", "দুঃখ", "ভয়", "আশা", "স্বপ্ন", "জীবন", "পৃথিবী", "সমাজ",
            "শিক্ষা", "স্বাস্থ্য", "চিকিৎসা", "ডাক্তার", "শিক্ষক", "ছাত্র", "ছাত্রী",
            "দয়া", "ক্ষমা", "মাফ", "অনুরোধ", "সাহায্য", "সমস্যা", "সমাধান", "চেষ্টা",
            "সফল", "উন্নতি", "নিরাপদ", "প্রয়োজন", "গুরুত্বপূর্ণ", "অবশ্যই", "সম্ভব",
            "ঠিক", "আসসালামু", "আলাইকুম", "সালাম", "নমস্কার", "আদাব", "কেমন", "আছেন",
            "ভালোবাসা", "শুভেচ্ছা", "অভিনন্দন", "জন্মদিন", "ঈদ", "মোবারক", "পহেলা",
            "বৈশাখ", "একুশে", "ফেব্রুয়ারি", "স্বাধীনতা", "বিজয়", "নাম", "ঠিকানা",
            "নম্বর", "রাস্তা", "শহর", "গ্রাম", "রেল", "গাড়ি", "বাস", "বিমান",
            "দোকান", "বাজার", "ব্যাংক", "হাসপাতাল", "থানা", "ডাকঘর", "মসজিদ",
            "মন্দির", "বইমেলা", "কবিতা", "গল্প", "উপন্যাস", "নাটক", "সিনেমা",
            "লিখছি", "লিখেছি", "পড়ছি", "পড়েছি", "পাঠাচ্ছি", "পাঠিয়েছি", "দিচ্ছি",
            "দিয়েছি", "নিচ্ছি", "নিয়েছি", "খাচ্ছি", "খেয়েছি", "ঘুমাচ্ছি", "উঠেছি",
            "থাকি", "থাকেন", "থাকব", "চলুন", "চল", "এসো", "আসুন", "বসুন", "দিন",
            "নিন", "দেখুন", "শুনুন", "বলুন", "পড়ুন", "লিখুন", "ভাবছি", "মনে",
            "হচ্ছে", "পারি", "পারেন", "পারব", "জানি না", "সম্ভবত", "নিশ্চয়ই", "এখনি",
            "পরে", "সাংবাদিক", "সরকার", "তথ্য", "প্রযুক্তি", "ব্যবহার", "তৈরি",
            "পরিবর্তন", "ব্যবস্থা", "সুবিধা", "অভিজ্ঞতা", "পরিবেশ", "প্রকৃতি"
        ).distinct()

        private val BANGLA_WORD_SET = BANGLA_WORDS.toHashSet()

        val ENGLISH_WORDS: List<String> = listOf(
            "the", "be", "to", "of", "and", "a", "in", "that", "have", "i",
            "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
            "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
            "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
            "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
            "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
            "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
            "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
            "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
            "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
            "hello", "hi", "hey", "thanks", "thank", "please", "sorry", "yes", "yeah", "okay",
            "ok", "good", "great", "nice", "awesome", "love", "happy", "morning", "night",
            "evening", "afternoon", "today", "tomorrow", "yesterday", "always", "never",
            "sometimes", "really", "very", "much", "more", "many", "best", "better",
            "friend", "family", "home", "house", "school", "college", "office", "phone",
            "message", "call", "text", "email", "address", "name", "number", "water",
            "food", "coffee", "tea", "bangla", "bengali", "bangladesh", "dhaka", "kolkata",
            "keyboard", "typing", "language", "english", "settings", "theme", "color",
            "height", "sound", "vibration", "clipboard", "emoji", "voice", "search",
            "help", "need", "support", "problem", "solution", "question", "answer",
            "check", "send", "receive", "write", "read", "watch", "listen", "speak",
            "wait", "start", "stop", "open", "close", "save", "delete", "clear", "reset",
            "update", "download", "install", "share", "copy", "paste", "done", "ready",
            "right", "wrong", "true", "false", "happy", "birthday", "congratulations",
            "welcome", "everyone", "everything", "nothing", "something", "anything",
            "where", "why", "while", "before", "between", "through", "during", "without",
            "around", "should", "could", "might", "must", "need", "going", "doing",
            "making", "looking", "coming", "working", "playing", "trying", "feeling",
            "getting", "having", "being", "saying", "telling", "asking", "knowing",
            "thinking", "seeing", "finding", "giving", "keeping", "leaving", "calling",
            "meeting", "waiting", "hoping", "wishing", "learning", "studying", "traveling"
        ).distinct()

        private val ENGLISH_WORD_SET = ENGLISH_WORDS.toHashSet()
    }
}
