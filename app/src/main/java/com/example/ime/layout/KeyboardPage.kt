package com.example.ime.layout

enum class KeyboardLanguage(val code: String, val label: String, val badgeText: String) {
    BANGLA("bn", "বাংলা (Bangla)", "ক"),
    ENGLISH("en", "English (US)", "En")
}

enum class KeyboardPage {
    BANGLA_PAGE_1,
    BANGLA_PAGE_2,
    BANGLA_PAGE_3,
    BANGLA_PAGE_4,
    ENGLISH_LOWER,
    ENGLISH_UPPER,
    ENGLISH_CAPS,
    ENGLISH_NUMBERS,
    ENGLISH_SYMBOLS
}
