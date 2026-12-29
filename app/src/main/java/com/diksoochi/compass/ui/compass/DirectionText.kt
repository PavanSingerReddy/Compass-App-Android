package com.diksoochi.compass.ui.compass

import androidx.annotation.StringRes
import com.diksoochi.compass.R
import com.diksoochi.compass.core.CompassDirection

/** Name in the app's language. */
@get:StringRes
val CompassDirection.nameRes: Int
    get() = when (this) {
        CompassDirection.NORTH -> R.string.direction_north
        CompassDirection.NORTH_EAST -> R.string.direction_north_east
        CompassDirection.EAST -> R.string.direction_east
        CompassDirection.SOUTH_EAST -> R.string.direction_south_east
        CompassDirection.SOUTH -> R.string.direction_south
        CompassDirection.SOUTH_WEST -> R.string.direction_south_west
        CompassDirection.WEST -> R.string.direction_west
        CompassDirection.NORTH_WEST -> R.string.direction_north_west
    }

/** Name in the other language, shown small underneath. */
@get:StringRes
val CompassDirection.secondaryNameRes: Int
    get() = when (this) {
        CompassDirection.NORTH -> R.string.secondary_north
        CompassDirection.NORTH_EAST -> R.string.secondary_north_east
        CompassDirection.EAST -> R.string.secondary_east
        CompassDirection.SOUTH_EAST -> R.string.secondary_south_east
        CompassDirection.SOUTH -> R.string.secondary_south
        CompassDirection.SOUTH_WEST -> R.string.secondary_south_west
        CompassDirection.WEST -> R.string.secondary_west
        CompassDirection.NORTH_WEST -> R.string.secondary_north_west
    }
