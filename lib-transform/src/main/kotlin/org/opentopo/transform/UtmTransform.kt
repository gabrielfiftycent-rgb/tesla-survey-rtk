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
}
