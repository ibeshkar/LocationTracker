package com.sap.codelab.utils.location

import androidx.test.ext.junit.runners.AndroidJUnit4
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GeoUtilsTest {

    @Test
    fun distance_is_reasonable() {
        val d = GeoUtils.distanceMeters(48.137154, 11.576124, 48.137500, 11.575500)
        assertTrue(d in 0f..500f)
    }

    @Test
    fun withinRadius_true_and_false() {
        val aLat = 48.137154
        val aLng = 11.576124
        val bLat = 48.138000
        val bLng = 11.576800

        assertTrue(GeoUtils.withinRadius(aLat, aLng, bLat, bLng, 200f))

        val far = GeoUtils.withinRadius(aLat, aLng, 48.15, 11.6, 200f)
        assertEquals(false, far)
    }
}