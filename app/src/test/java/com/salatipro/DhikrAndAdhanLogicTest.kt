package com.salatipro

import com.salatipro.core.scheduling.DhikrReminderScheduler
import com.salatipro.domain.model.AuthenticDhikrCatalog
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying quiet-hour wrap-around logic, non-consecutive Dhikr repeat prevention,
 * and catalog variety for Dhikr notifications.
 */
class DhikrAndAdhanLogicTest {

    @Test
    fun `quiet hours handle overnight wrap-around ranges like 23 to 5 accurately`() {
        assertTrue(DhikrReminderScheduler.isQuietHour(23, 23, 5))
        assertTrue(DhikrReminderScheduler.isQuietHour(0, 23, 5))
        assertTrue(DhikrReminderScheduler.isQuietHour(4, 23, 5))
        assertFalse(DhikrReminderScheduler.isQuietHour(5, 23, 5))
        assertFalse(DhikrReminderScheduler.isQuietHour(14, 23, 5))
        assertFalse(DhikrReminderScheduler.isQuietHour(22, 23, 5))
    }

    @Test
    fun `quiet hours handle daytime ranges and disabled equal-hour range accurately`() {
        assertTrue(DhikrReminderScheduler.isQuietHour(13, 13, 15))
        assertTrue(DhikrReminderScheduler.isQuietHour(14, 13, 15))
        assertFalse(DhikrReminderScheduler.isQuietHour(15, 13, 15))
        assertFalse(DhikrReminderScheduler.isQuietHour(12, 13, 15))
        assertFalse(DhikrReminderScheduler.isQuietHour(10, 10, 10))
    }

    @Test
    fun `selectNonRepeatingDhikr never repeats the immediately previous Dhikr when pool has multiple items`() {
        val pool = AuthenticDhikrCatalog.ALL.map { it.text }
        assertTrue("Expected varied Dhikr catalog (>= 12 items)", pool.size >= 12)
        val first = pool.first()
        val next = DhikrReminderScheduler.selectNonRepeatingDhikr(pool, first)
        assertNotEquals(first, next)
    }
}
