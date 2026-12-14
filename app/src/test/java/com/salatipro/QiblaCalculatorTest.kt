package com.salatipro

import com.salatipro.core.calculation.QiblaCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Independent unit tests for Great-Circle Qibla bearing, magnetic declination conversion,
 * signed relative rotation wrap-around, and Haversine distance to the Holy Kaaba.
 */
class QiblaCalculatorTest {

    @Test
    fun `great circle Qibla bearings match expected geographic bearings for known global cities`() {
        // Riyadh, Saudi Arabia (24.7136 N, 46.6753 E) -> ~244.7 deg (WSW)
        assertEquals(244.7, QiblaCalculator.calculateQiblaDirection(24.7136, 46.6753), 1.5)

        // Sanaa, Yemen (15.3694 N, 44.1910 E) -> ~326.1 deg (NNW)
        assertEquals(326.1, QiblaCalculator.calculateQiblaDirection(15.3694, 44.1910), 1.5)

        // Cairo, Egypt (30.0444 N, 31.2357 E) -> ~136.1 deg (SE)
        assertEquals(136.1, QiblaCalculator.calculateQiblaDirection(30.0444, 31.2357), 1.5)

        // Istanbul, Turkey (41.0082 N, 28.9784 E) -> ~151.6 deg (SSE)
        assertEquals(151.6, QiblaCalculator.calculateQiblaDirection(41.0082, 28.9784), 1.5)

        // London, UK (51.5074 N, -0.1278 W) -> ~119.0 deg (ESE)
        assertEquals(119.0, QiblaCalculator.calculateQiblaDirection(51.5074, -0.1278), 1.5)

        // New York, USA (40.7128 N, -74.0060 W) -> ~58.5 deg (ENE)
        assertEquals(58.5, QiblaCalculator.calculateQiblaDirection(40.7128, -74.0060), 1.5)

        // Jakarta, Indonesia (-6.2088 S, 106.8456 E) -> ~295.1 deg (WNW)
        assertEquals(295.1, QiblaCalculator.calculateQiblaDirection(-6.2088, 106.8456), 1.5)

        // Tokyo, Japan (35.6762 N, 139.6503 E) -> ~293.0 deg (WNW)
        assertEquals(293.0, QiblaCalculator.calculateQiblaDirection(35.6762, 139.6503), 1.5)
    }

    @Test
    fun `magnetic declination conversion normalizes across 0 and 360 boundaries`() {
        // Positive eastern declination (+3.5 deg)
        assertEquals(3.5, QiblaCalculator.magneticToTrueHeading(0.0, 3.5), 0.01)
        assertEquals(1.5, QiblaCalculator.magneticToTrueHeading(358.0, 3.5), 0.01)

        // Negative western declination (-12.5 deg, e.g., New York)
        assertEquals(347.5, QiblaCalculator.magneticToTrueHeading(0.0, -12.5), 0.01)
        assertEquals(46.0, QiblaCalculator.magneticToTrueHeading(58.5, -12.5), 0.01)
    }

    @Test
    fun `relativeRotationToQibla returns shortest signed angle in -180 to +180`() {
        assertEquals(10.0, QiblaCalculator.relativeRotationToQibla(5.0, 355.0), 0.01)
        assertEquals(-10.0, QiblaCalculator.relativeRotationToQibla(355.0, 5.0), 0.01)
        assertEquals(0.0, QiblaCalculator.relativeRotationToQibla(244.7, 244.7), 0.01)
        assertEquals(90.0, QiblaCalculator.relativeRotationToQibla(180.0, 90.0), 0.01)
        assertEquals(-90.0, QiblaCalculator.relativeRotationToQibla(90.0, 180.0), 0.01)
    }

    @Test
    fun `distanceToKaabaKm computes accurate Haversine distances`() {
        // At the Kaaba itself -> ~0 km
        assertTrue(QiblaCalculator.distanceToKaabaKm(QiblaCalculator.KAABA_LAT, QiblaCalculator.KAABA_LON) < 0.1)

        // Riyadh to Makkah -> ~790 km
        val riyadhKm = QiblaCalculator.distanceToKaabaKm(24.7136, 46.6753)
        assertTrue("Expected Riyadh-Makkah ~790 km, got $riyadhKm", riyadhKm in 770.0..810.0)

        // Sanaa to Makkah -> ~815 km
        val sanaaKm = QiblaCalculator.distanceToKaabaKm(15.3694, 44.1910)
        assertTrue("Expected Sanaa-Makkah ~815 km, got $sanaaKm", sanaaKm in 790.0..840.0)
    }
}
