package com.diksoochi.compass.ui.compass

import androidx.annotation.StringRes
import com.diksoochi.compass.R
import com.diksoochi.compass.core.CompassDirection

/** The direction's name, in whichever language it is looked up. */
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
