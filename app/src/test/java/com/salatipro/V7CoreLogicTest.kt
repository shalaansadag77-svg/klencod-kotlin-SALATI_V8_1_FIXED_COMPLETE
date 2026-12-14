package com.salatipro

import com.salatipro.domain.model.AuthenticDhikrCatalog
import com.salatipro.domain.model.QuranStructure
import com.salatipro.domain.model.V7VerifiedIslamicContent
import com.salatipro.presentation.v7.compareArabicRecitation
import com.salatipro.presentation.v7.normalizeArabicForHifz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V7CoreLogicTest {

    @Test
    fun quranStructureConstantsAreExact() {
        assertEquals(114, QuranStructure.TOTAL_SURAHS)
        assertEquals(6236, QuranStructure.TOTAL_AYAHS)
        assertEquals(604, QuranStructure.TOTAL_PAGES)
        assertEquals(30, QuranStructure.TOTAL_JUZ)
    }

    @Test
    fun khatma30DayPlanComputesValidDailyTargets() {
        val plan = QuranStructure.computePlan(
            totalDays = 30,
            restDaysPerWeek = 0,
            completedAyahs = 0,
            sessionsPerDay = 2
        )
        assertEquals(30, plan.activeDays)
        assertEquals(6236, plan.remainingAyahs)
        assertEquals(208, plan.ayahsPerDay) // ceil(6236 / 30) = 208
        assertTrue(plan.pagesPerDay in 20.0..20.5)
        assertEquals(104, plan.ayahsPerSession)
    }

    @Test
    fun khatmaWithRestDaysAdjustsActiveDays() {
        val plan = QuranStructure.computePlan(
            totalDays = 35,
            restDaysPerWeek = 2,
            completedAyahs = 1236,
            sessionsPerDay = 2
        )
        assertEquals(25, plan.activeDays)
        assertEquals(5000, plan.remainingAyahs)
        assertEquals(200, plan.ayahsPerDay)
    }

    @Test
    fun dhikrCatalogHasVariedAuthenticItemsWithoutAppName() {
        assertTrue(AuthenticDhikrCatalog.ALL.size >= 18)
        assertEquals(AuthenticDhikrCatalog.ALL.size, AuthenticDhikrCatalog.ALL.map { it.id }.toSet().size)
        AuthenticDhikrCatalog.ALL.forEach { item ->
            assertTrue(item.arabicText.isNotBlank())
            assertTrue(item.reference.isNotBlank())
            assertTrue(!item.arabicText.contains("صلاتي") && !item.arabicText.contains("SALATI"))
        }
    }

    @Test
    fun quranOfEmotionsHasNineStatesWithThreeVerifiedVersesEach() {
        assertEquals(9, V7VerifiedIslamicContent.EMOTIONS.size)
        V7VerifiedIslamicContent.EMOTIONS.forEach { emo ->
            assertEquals(3, emo.verses.size)
            assertTrue(emo.hadith.source.isNotBlank())
            assertTrue(emo.hadith.grading.isNotBlank())
        }
    }

    @Test
    fun propheticDayHasAuthenticPrayerPeriodTimeline() {
        assertTrue(V7VerifiedIslamicContent.PROPHETIC_DAY.size >= 8)
        V7VerifiedIslamicContent.PROPHETIC_DAY.forEach { lesson ->
            assertTrue(lesson.prayerAnchor.isNotBlank())
            assertTrue(lesson.hadith.source.isNotBlank())
        }
    }

    @Test
    fun smartHifzComparisonDetectsExactMatchAndMissingWords() {
        val ayah = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val exact = compareArabicRecitation(ayah, "بسم الله الرحمن الرحيم")
        assertEquals(100, exact.matchPercent)
        assertTrue(exact.missingWords.isEmpty())

        val partial = compareArabicRecitation(ayah, "بسم الله الرحيم")
        assertTrue(partial.matchPercent in 70..80)
        assertTrue(partial.missingWords.isNotEmpty())
        assertTrue(normalizeArabicForHifz("الْحَمْدُ لِلَّهِ").contains("الحمد"))
    }
}
