package com.salatipro

import com.salatipro.domain.model.AppSettings
import com.salatipro.domain.model.MadaniMushafIndex
import com.salatipro.domain.model.V8VerifiedContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V8MushafAndContentTest {

    @Test
    fun `default Quran reader mode is Printed Madani Mushaf continuous page`() {
        val defaults = AppSettings()
        assertTrue(
            "Default Quran mode must be Printed Madani Mushaf continuous page",
            defaults.quranMushafContinuousMode
        )
    }

    @Test
    fun `MadaniMushafIndex covers all 114 Surahs across 604 pages monotonically`() {
        assertEquals(604, MadaniMushafIndex.TOTAL_PAGES)
        assertEquals(114, MadaniMushafIndex.SURAH_START_PAGES.size)
        assertEquals(1, MadaniMushafIndex.startPageForSurah(1))
        assertEquals(2, MadaniMushafIndex.startPageForSurah(2))
        assertEquals(604, MadaniMushafIndex.startPageForSurah(114))

        for (i in 1 until MadaniMushafIndex.SURAH_START_PAGES.size) {
            val prev = MadaniMushafIndex.SURAH_START_PAGES[i - 1]
            val curr = MadaniMushafIndex.SURAH_START_PAGES[i]
            assertTrue(
                "Surah ${i + 1} start page ($curr) must be >= Surah $i start page ($prev)",
                curr >= prev
            )
            assertTrue("Start page must be within 1..604", curr in 1..604)
        }
    }

    @Test
    fun `MadaniMushafIndex covers all 30 Juz strictly increasing`() {
        assertEquals(30, MadaniMushafIndex.JUZ_START_PAGES.size)
        assertEquals(1, MadaniMushafIndex.JUZ_START_PAGES.first())
        assertEquals(582, MadaniMushafIndex.JUZ_START_PAGES.last())

        for (i in 1 until MadaniMushafIndex.JUZ_START_PAGES.size) {
            assertTrue(
                "Juz ${i + 1} start page must be > Juz $i start page",
                MadaniMushafIndex.JUZ_START_PAGES[i] > MadaniMushafIndex.JUZ_START_PAGES[i - 1]
            )
        }
    }

    @Test
    fun `surahNumberForPage and juzNumberForPage map key Mushaf pages accurately`() {
        assertEquals(1, MadaniMushafIndex.surahNumberForPage(1))
        assertEquals(2, MadaniMushafIndex.surahNumberForPage(2))
        assertEquals(18, MadaniMushafIndex.surahNumberForPage(293))
        assertEquals(36, MadaniMushafIndex.surahNumberForPage(440))
        assertEquals(114, MadaniMushafIndex.surahNumberForPage(604))

        assertEquals(1, MadaniMushafIndex.juzNumberForPage(1))
        assertEquals(2, MadaniMushafIndex.juzNumberForPage(22))
        assertEquals(30, MadaniMushafIndex.juzNumberForPage(582))
        assertEquals(30, MadaniMushafIndex.juzNumberForPage(604))
    }

    @Test
    fun `toArabicDigits converts Western digits to Arabic-Indic numerals`() {
        assertEquals("١", MadaniMushafIndex.toArabicDigits(1))
        assertEquals("٢٨٦", MadaniMushafIndex.toArabicDigits(286))
        assertEquals("٦٠٤", MadaniMushafIndex.toArabicDigits(604))
    }

    @Test
    fun `verified daily hadiths, dua encyclopedia, and hajj topics are non-empty and sourced`() {
        assertTrue(V8VerifiedContent.DAILY_HADITHS.size >= 7)
        V8VerifiedContent.DAILY_HADITHS.forEach { hadith ->
            assertTrue(hadith.arabicText.isNotBlank())
            assertTrue(hadith.source.isNotBlank())
        }

        assertTrue(V8VerifiedContent.DUA_ENCYCLOPEDIA.size >= 10)
        V8VerifiedContent.DUA_ENCYCLOPEDIA.forEach { dua ->
            assertTrue(dua.title.isNotBlank())
            assertTrue(dua.arabicText.isNotBlank())
            assertTrue(dua.source.isNotBlank())
        }

        assertTrue(V8VerifiedContent.HAJJ_GUIDE_TOPICS.size >= 3)
        V8VerifiedContent.HAJJ_GUIDE_TOPICS.forEach { topic ->
            assertTrue(topic.steps.isNotEmpty())
        }
    }
}
