package com.deadlinehub.app.domain.detector

import java.text.Normalizer

/**
 * Normalizes input text into a canonical representation for signal extraction.
 *
 * The original raw text is untouched; this normalizer is used solely by the detector.
 * It standardizes full-width punctuation/digits, trims whitespace, and applies
 * language-safe lowercase while strictly preserving Vietnamese diacritics and Japanese scripts.
 */
object TextNormalizer {
    fun normalize(text: String): String {
        if (text.isBlank()) return ""

        // 1. Unicode NFKC normalization (normalizes full-width ASCII/digits, e.g. １２３ -> 123, ： -> :)
        val nfkc = Normalizer.normalize(text, Normalizer.Form.NFKC)

        // 2. Normalize special punctuation marks
        val normalizedPunctuation =
            nfkc
                .replace('“', '"')
                .replace('”', '"')
                .replace('‘', '\'')
                .replace('’', '\'')
                .replace('–', '-')
                .replace('—', '-')
                .replace('〜', '~')
                .replace('～', '~')
                .replace('\uFEFF', ' ') // Zero-width no-break space
                .replace('\u200B', ' ') // Zero-width space

        // 3. Lowercase (safe for EN, VN, JA)
        val lower = normalizedPunctuation.lowercase()

        // 4. Collapse repeated whitespace and trim
        return lower.replace(WHITESPACE_REGEX, " ").trim()
    }

    private val WHITESPACE_REGEX = "\\s+".toRegex()
}
