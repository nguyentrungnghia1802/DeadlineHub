package com.deadlinehub.app.domain.detector

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {
    @Test
    fun `normalizes full-width digits and punctuation to ASCII`() {
        val input = "１３：００に提出してください〜"
        val expected = "13:00に提出してください~"
        assertEquals(expected, TextNormalizer.normalize(input))
    }

    @Test
    fun `collapses extra whitespace, tabs, and newlines`() {
        val input = "  Please   send \n the report \t by Friday.  "
        val expected = "please send the report by friday."
        assertEquals(expected, TextNormalizer.normalize(input))
    }

    @Test
    fun `preserves Vietnamese diacritics and casing normalization`() {
        val input = "HẠN CHÓT: 17h00 ngày mai nộp bài!"
        val expected = "hạn chót: 17h00 ngày mai nộp bài!"
        assertEquals(expected, TextNormalizer.normalize(input))
    }

    @Test
    fun `preserves mentions and slashes`() {
        val input = "@Huy mai trước 13h/14h gửi slide nhé"
        val expected = "@huy mai trước 13h/14h gửi slide nhé"
        assertEquals(expected, TextNormalizer.normalize(input))
    }

    @Test
    fun `returns empty string for blank input`() {
        assertEquals("", TextNormalizer.normalize(""))
        assertEquals("", TextNormalizer.normalize("   \n\t  "))
    }
}
