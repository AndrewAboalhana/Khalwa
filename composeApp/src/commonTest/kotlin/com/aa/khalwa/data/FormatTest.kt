package com.aa.khalwa.data

import com.aa.khalwa.data.katameros.stripHtml
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FormatTest {
    @Test fun arabicDigits() = assertEquals("٣٠٥", 305.toArabicDigits())

    @Test fun normalizeStripsDiacriticsAndUnifiesLetters() {
        assertEquals(normalizeArabic("اللهُ"), normalizeArabic("الله"))
        assertEquals(normalizeArabic("أحب"), normalizeArabic("احب"))
        assertEquals(normalizeArabic("مَحَبَّةٌ"), normalizeArabic("محبة"))
        assertEquals(normalizeArabic("هدى"), normalizeArabic("هدي"))
    }

    @Test fun normalizedQueryMatchesDiacriticVerse() {
        val verse = normalizeArabic("لأَنَّهُ هٰكَذَا أَحَبَّ ٱللهُ ٱلْعَالَمَ")
        assertTrue(verse.contains(normalizeArabic("احب الله")))
    }

    @Test fun stripHtmlKeepsTextAndParagraphs() {
        assertEquals("سطر ١\nسطر ٢", stripHtml("<p>سطر ١</p><p>سطر ٢</p>"))
        assertEquals("a & b", stripHtml("<b>a</b> &amp; b"))
    }
}
