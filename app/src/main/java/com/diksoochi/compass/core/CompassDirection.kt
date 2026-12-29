package com.diksoochi.compass.core

/** The eight directions, clockwise from north. The order matters: [fromDegrees] indexes into it. */
enum class CompassDirection {
    NORTH,
    NORTH_EAST,
    EAST,
    SOUTH_EAST,
    SOUTH,
    SOUTH_WEST,
    WEST,
    NORTH_WEST;

    /** Exact heading of this direction: 0, 45, 90 … 315. */
    val centerDegrees: Float get() = ordinal * SECTOR_DEGREES

    companion object {
        const val SECTOR_DEGREES = 45f

        /**
         * Each direction owns the 45° sector centred on it, lower edge included and upper edge
         * excluded. North therefore covers 337.5° up to 22.5°, across the 0° seam.
         */
        fun fromDegrees(degrees: Float): CompassDirection {
            val shifted = CompassMath.normalize(degrees + SECTOR_DEGREES / 2f)
            return entries[(shifted / SECTOR_DEGREES).toInt().coerceIn(0, entries.lastIndex)]
        }
    }
}
