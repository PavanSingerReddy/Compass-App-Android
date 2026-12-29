package com.diksoochi.compass.ui.calibration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diksoochi.compass.R
import com.diksoochi.compass.ui.compass.CompassViewModel
import com.diksoochi.compass.ui.components.FigureEightAnimation
import com.diksoochi.compass.ui.components.IconTextButton
import com.diksoochi.compass.ui.components.StatusCard
import com.diksoochi.compass.ui.components.SubScreen
import com.diksoochi.compass.ui.components.WholeWordsText
import com.diksoochi.compass.ui.theme.ForestGreen

/**
 * Shows the movement that helps the phone correct its own sensor, with the live sensor status so the
 * user can see it improve. The button only closes the screen and does not claim to calibrate.
 */
@Composable
fun CalibrationScreen(viewModel: CompassViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val animationDescription = stringResource(R.string.calibration_animation_description)

    SubScreen(
        title = stringResource(R.string.calibration),
        onBack = onBack,
        footer = {
            IconTextButton(
                text = stringResource(R.string.calibration_done),
                icon = R.drawable.ic_check,
                onClick = onBack,
                textStyle = typography.titleMedium,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) {
        FigureEightAnimation(
            Modifier
                .fillMaxWidth()
                .height(248.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(ForestGreen)
                .semantics { contentDescription = animationDescription },
        )
        Spacer(Modifier.height(18.dp))
        WholeWordsText(
            text = stringResource(R.string.move_your_phone),
            style = typography.headlineSmall,
            color = colors.primary,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.calibration_instruction) + " " +
                stringResource(R.string.calibration_repeat),
            style = typography.bodyLarge,
            color = colors.onBackground,
        )
        Spacer(Modifier.height(18.dp))
        Text(
            text = stringResource(R.string.sensor_status),
            style = typography.titleSmall,
            color = colors.onSurfaceVariant,
        )
        Spacer(Modifier.height(6.dp))
        StatusCard(state, Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.calibration_note),
            style = typography.bodyMedium,
            color = colors.onSurfaceVariant,
        )
    }
}
