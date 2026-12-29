package com.diksoochi.compass.ui.compass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import com.diksoochi.compass.core.CompassMath
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Animates between sensor readings so that the dial glides at the full frame rate.
 *
 * The returned angle is *unwrapped*: turning from 359° to 1° takes it from 359 to 361, not back
 * through 180. Each new target is reached by adding the shortest turn to the previous target, so the
 * dial never spins the long way round. Read the value only while drawing; it changes every frame.
 */
@Composable
fun rememberDialHeading(headings: Flow<Float>): State<Float> {
    val animatable = remember { Animatable(0f) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(headings, lifecycle) {
        var target: Float? = null
        // Leaving the screen ends this collection, which in turn lets the sensors switch off.
        headings.flowWithLifecycle(lifecycle).collect { heading ->
            val previous = target
            if (previous == null) {
                target = heading
                animatable.snapTo(heading)
                return@collect
            }
            val delta = CompassMath.shortestDelta(previous, heading)
            // A phone at rest still reports minute changes. Ignoring them lets the screen go idle.
            if (abs(delta) < MIN_VISIBLE_CHANGE_DEGREES) return@collect
            val next = previous + delta
            target = next
            // Launched, not awaited: retargeting a running animation keeps its current speed.
            launch { animatable.animateTo(next, DIAL_SPRING) }
        }
    }
    return animatable.asState()
}

private const val MIN_VISIBLE_CHANGE_DEGREES = 0.15f

/** Critically damped: it settles without swinging past the heading. */
private val DIAL_SPRING = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 180f,
)
