package com.alhaqli.noorramadan.utils

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    /**
     * Calculates great-circle bearing from (lat, lng) to the Holy Kaaba in degrees (0..360 clockwise from North).
     */
    fun bearingToKaaba(lat: Double, lng: Double): Double {
        val latRad = lat * PI / 180.0
        val kaabaLatRad = KAABA_LAT * PI / 180.0
        val dLngRad = (KAABA_LNG - lng) * PI / 180.0

        val y = sin(dLngRad)
        val x = cos(latRad) * Math.tan(kaabaLatRad) - sin(latRad) * cos(dLngRad)
        val deg = atan2(y, x) * 180.0 / PI
        return ((deg % 360.0) + 360.0) % 360.0
    }

    /**
     * Calculates Haversine distance in kilometers to the Holy Kaaba.
     */
    fun distanceKmToKaaba(lat: Double, lng: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = (KAABA_LAT - lat) * PI / 180.0
        val dLng = (KAABA_LNG - lng) * PI / 180.0
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat * PI / 180.0) * cos(KAABA_LAT * PI / 180.0) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun directionLabelAr(bearing: Double): String {
        val normalized = ((bearing % 360.0) + 360.0) % 360.0
        return when {
            normalized >= 337.5 || normalized < 22.5 -> "شمالاً"
            normalized < 67.5 -> "شمال شرق"
            normalized < 112.5 -> "شرقاً"
            normalized < 157.5 -> "جنوب شرق"
            normalized < 202.5 -> "جنوباً"
            normalized < 247.5 -> "جنوب غرب"
            normalized < 292.5 -> "غرباً"
            else -> "شمال غرب"
        }
    }
}
