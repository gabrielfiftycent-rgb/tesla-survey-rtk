package org.opentopo.transform

import org.junit.Test
import org.junit.Assert.assertEquals

class UtmTransformTest {
    @Test fun centralMeridianSouth() {
        val utm = UtmTransform(17, true)
        val p = utm.forward(GeographicCoordinate(0.0, -81.0))
        assertEquals(32717, utm.epsg)
        assertEquals(500000.0, p.eastingM, 0.001)
        assertEquals(10000000.0, p.northingM, 0.001)
    }
    @Test fun centralMeridianNorth() {
        val utm = UtmTransform(18, false)
        val p = utm.forward(GeographicCoordinate(0.0, -75.0))
        assertEquals(32618, utm.epsg)
        assertEquals(500000.0, p.eastingM, 0.001)
        assertEquals(0.0, p.northingM, 0.001)
    }
}
