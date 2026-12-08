package org.opentopo.transform

/** WGS84 UTM, fixed zone and hemisphere for a project. */
data class UtmTransform(val zone: Int, val south: Boolean) {
    init { require(zone in 1..60) }
    val epsg: Int get() = (if (south) 32700 else 32600) + zone

    fun forward(coord: GeographicCoordinate): ProjectedCoordinate {
        require(coord.latitudeDeg in -80.0..84.0)
        require(coord.longitudeDeg in -180.0..180.0)
        val meridian = zone * 6.0 - 183.0
        require(kotlin.math.abs(coord.longitudeDeg - meridian) <= 6.0)
        val f = 1.0 / 298.257223563
        return TransverseMercator.forward(
            coord.latitudeDeg, coord.longitudeDeg, meridian,
            0.9996, 500000.0, if (south) 10000000.0 else 0.0,
            2 * f - f * f,
        )
    }
    /** Invert the same WGS84 projection by local Newton iteration. */
    fun inverse(easting: Double, northing: Double, height: Double): GeographicCoordinate {
        require(easting in 100000.0..900000.0 && northing in 0.0..10000000.0)
        require(height.isFinite())
        val meridian = zone * 6.0 - 183.0
        var lat = (northing - if (south) 10000000.0 else 0.0) / 111132.0
        var lon = meridian
        val h = 0.000001
        repeat(15) {
            val p = forward(GeographicCoordinate(lat, lon))
            val de = easting - p.eastingM
            val dn = northing - p.northingM
            if (kotlin.math.hypot(de, dn) < 0.00001)
                return GeographicCoordinate(lat, lon, height)
            val a = forward(GeographicCoordinate(lat + h, lon))
            val b = forward(GeographicCoordinate(lat, lon + h))
            val eLat = (a.eastingM - p.eastingM) / h
            val nLat = (a.northingM - p.northingM) / h
            val eLon = (b.eastingM - p.eastingM) / h
            val nLon = (b.northingM - p.northingM) / h
            val det = eLat * nLon - eLon * nLat
            require(kotlin.math.abs(det) > 1.0)
            lat += (de * nLon - dn * eLon) / det
            lon += (dn * eLat - de * nLat) / det
        }
        error("No convergence in UTM inverse")
    }
}
