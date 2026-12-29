package com.diksoochi.compass.ui.howto

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.diksoochi.compass.R
import com.diksoochi.compass.ui.components.Illustration
import com.diksoochi.compass.ui.components.Picture
import com.diksoochi.compass.ui.components.SubScreen
import com.diksoochi.compass.ui.components.WholeWordsText

private enum class Tip(val picture: Picture, @param:StringRes val title: Int, @param:StringRes val body: Int) {
    HOLD(Picture.HOLD_FLAT, R.string.howto_hold_title, R.string.howto_hold_body),
    TURN(Picture.TURN, R.string.howto_turn_title, R.string.howto_turn_body),
    NEEDLE(Picture.NEEDLE, R.string.howto_needle_title, R.string.howto_needle_body),
    MAGNETS(Picture.NO_MAGNETS, R.string.howto_magnet_title, R.string.howto_magnet_body),
    OUTDOORS(Picture.OUTDOORS, R.string.howto_outdoors_title, R.string.howto_outdoors_body),
    CALIBRATE(Picture.FIGURE_EIGHT, R.string.howto_calibrate_title, R.string.howto_calibrate_body),
}

@Composable
fun HowToScreen(onBack: () -> Unit) {
    SubScreen(title = stringResource(R.string.how_to_use), onBack = onBack) {
        Tip.entries.forEachIndexed { index, tip ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            TipRow(tip)
        }
    }
}

@Composable
private fun TipRow(tip: Tip) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 18.dp)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Illustration(tip.picture, Modifier.size(104.dp))
        Column(Modifier.weight(1f)) {
            WholeWordsText(
                text = stringResource(tip.title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = stringResource(tip.body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
