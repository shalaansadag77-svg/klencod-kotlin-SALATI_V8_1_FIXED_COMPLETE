package com.salatipro.core.calculation

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Computes exact Great-Circle initial bearing to the Holy Kaaba (clockwise from True North, 0..360 deg),
 * signed shortest relative turn angle (-180..+180 deg), and Haversine distance in km.
 *
 * Kaaba exact geodesic coordinates: 21.422487° N, 39.826206° E.
 */
object QiblaCalculator {
    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0088

    /**
     * Returns true geographic initial bearing from (latitude, longitude) to the Holy Kaaba in [0, 360).
     */
    fun calculateQiblaDirection(latitude: Double, longitude: Double): Double {
        val phi1 = Math.toRadians(latitude)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - longitude)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return ((bearing % 360.0) + 360.0) % 360.0
    }

    /**
     * Converts magnetic heading to true geographic heading using local magnetic declination.
     * TrueHeading = (MagneticHeading + Declination) mod 360.
     */
    fun magneticToTrueHeading(magneticHeadingDeg: Double, declinationDeg: Double): Double {
        return (((magneticHeadingDeg + declinationDeg) % 360.0) + 360.0) % 360.0
    }

    /**
     * Computes signed shortest rotation (-180..+180 deg) required from trueHeadingDeg to face qiblaBearingDeg.
     * Positive = turn clockwise (right); Negative = turn counter-clockwise (left).
     */
    fun relativeRotationToQibla(qiblaBearingDeg: Double, trueHeadingDeg: Double): Double {
        val diff = ((qiblaBearingDeg - trueHeadingDeg) % 360.0 + 540.0) % 360.0 - 180.0
        return diff
    }

    fun distanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val a = sin(dLat / 2.0) * sin(dLat / 2.0) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2.0) * sin(dLon / 2.0)
        val c = 2.0 * atan2(sqrt(a), sqrt((1.0 - a).coerceAtLeast(0.0)))
        return EARTH_RADIUS_KM * c
    }
}
