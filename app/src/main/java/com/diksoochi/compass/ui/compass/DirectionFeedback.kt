package com.diksoochi.compass.ui.compass

import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.diksoochi.compass.R
import com.diksoochi.compass.core.CompassDirection

/**
 * Gives a gentle buzz and/or a soft sound when the user has turned to a new direction. North gets a
 * firmer buzz. Haptics go through the view, so no vibration permission is needed and the phone's own
 * touch-vibration setting is respected.
 */
@Composable
fun DirectionFeedback(direction: CompassDirection?, hapticsEnabled: Boolean, soundEnabled: Boolean) {
    val view = LocalView.current
    val playSound = rememberDirectionSound(soundEnabled)
    val haptics by rememberUpdatedState(hapticsEnabled)
    var previous by remember { mutableStateOf<CompassDirection?>(null) }

    LaunchedEffect(direction) {
        val last = previous
        previous = direction
        // The first direction after opening the app is not a change.
        if (direction == null || last == null || direction == last) return@LaunchedEffect
        if (haptics) {
            view.performHapticFeedback(
                when {
                    direction != CompassDirection.NORTH -> HapticFeedbackConstants.CONTEXT_CLICK
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> HapticFeedbackConstants.CONFIRM
                    else -> HapticFeedbackConstants.LONG_PRESS
                },
            )
        }
        playSound.value()
    }
}

/** Loads the sound only while the setting is on, which it is not by default. */
@Composable
private fun rememberDirectionSound(enabled: Boolean) = run {
    val context = LocalContext.current.applicationContext
    var play by remember { mutableStateOf({}) }

    DisposableEffect(enabled) {
        if (!enabled) return@DisposableEffect onDispose { }
        val pool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
        val soundId = pool.load(context, R.raw.direction_change, 1)
        play = { pool.play(soundId, 0.7f, 0.7f, 1, 0, 1f) }
        onDispose {
            play = {}
            pool.release()
        }
    }
    rememberUpdatedState(play)
}
