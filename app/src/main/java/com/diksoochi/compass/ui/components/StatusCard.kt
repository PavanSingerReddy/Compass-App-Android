package com.diksoochi.compass.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.diksoochi.compass.R
import com.diksoochi.compass.ui.compass.CompassUiState
import com.diksoochi.compass.ui.compass.SensorStatus

private enum class Tone { CALM, CAUTION, WARNING }

private data class StatusContent(
    @param:StringRes val title: Int,
    @param:StringRes val detail: Int,
    @param:DrawableRes val icon: Int,
    val tone: Tone,
)

private fun CompassUiState.statusContent(): StatusContent = when (this) {
    CompassUiState.Starting -> StatusContent(
        R.string.compass_starting, R.string.compass_starting_detail, R.drawable.ic_info, Tone.CALM,
    )
    CompassUiState.SensorMissing -> StatusContent(
        R.string.sensor_missing, R.string.sensor_missing_detail, R.drawable.ic_sensors_off, Tone.WARNING,
    )
    CompassUiState.NotResponding -> StatusContent(
        R.string.sensor_not_responding, R.string.sensor_not_responding_detail,
        R.drawable.ic_sensors_off, Tone.WARNING,
    )
    is CompassUiState.Active -> when (status) {
        SensorStatus.GOOD -> StatusContent(
            R.string.status_good, R.string.status_good_detail, R.drawable.ic_check_circle, Tone.CALM,
        )
        SensorStatus.FAIR -> StatusContent(
            R.string.status_fair, R.string.status_fair_detail, R.drawable.ic_info, Tone.CAUTION,
        )
        SensorStatus.LOW -> StatusContent(
            R.string.status_low, R.string.status_low_detail, R.drawable.ic_warning, Tone.CAUTION,
        )
        SensorStatus.NEEDS_CALIBRATION -> StatusContent(
            R.string.status_needs_calibration, R.string.status_needs_calibration_detail,
            R.drawable.ic_error, Tone.WARNING,
        )
        SensorStatus.INTERFERENCE -> StatusContent(
            R.string.status_interference, R.string.status_interference_detail,
            R.drawable.ic_warning, Tone.WARNING,
        )
    }
}

/**
 * Says in words how far the reading can be trusted. Icon shape and wording both change with the
 * status; colour only underlines it.
 */
@Composable
fun StatusCard(
    state: CompassUiState,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val content = state.statusContent()
    val colors = MaterialTheme.colorScheme
    val (container, foreground) = when (content.tone) {
        Tone.CALM -> colors.primaryContainer to colors.onPrimaryContainer
        Tone.CAUTION -> colors.secondaryContainer to colors.onSecondaryContainer
        Tone.WARNING -> colors.errorContainer to colors.onErrorContainer
    }
    val cardModifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(1.dp, foreground.copy(alpha = 0.18f))

    val body: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(content.icon), contentDescription = null, Modifier.size(32.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(content.title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(content.detail), style = MaterialTheme.typography.bodySmall)
            }
            if (onClick != null) {
                Icon(
                    painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Surface(
            onClick = onClick,
            modifier = cardModifier.pressScale(interactionSource),
            shape = shape,
            color = container,
            contentColor = foreground,
            border = border,
            interactionSource = interactionSource,
            content = body,
        )
    } else {
        Surface(
            modifier = cardModifier,
            shape = shape,
            color = container,
            contentColor = foreground,
            border = border,
            content = body,
        )
    }
}
