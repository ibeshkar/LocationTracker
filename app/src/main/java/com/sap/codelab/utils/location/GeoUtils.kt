package com.sap.codelab.utils.location

import android.location.Location

internal object GeoUtils {

    /** Returns distance in meters between (aLat,aLng) and (bLat,bLng). */
    fun distanceMeters(aLat: Double, aLng: Double, bLat: Double, bLng: Double): Float {
        val out = FloatArray(1)
        Location.distanceBetween(aLat, aLng, bLat, bLng, out)
        return out[0]
    }

    fun withinRadius(aLat: Double, aLng: Double, bLat: Double, bLng: Double, radiusMeters: Float): Boolean {
        return distanceMeters(aLat, aLng, bLat, bLng) <= radiusMeters
    }
}