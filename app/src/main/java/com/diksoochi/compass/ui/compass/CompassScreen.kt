package com.diksoochi.compass.ui.compass

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diksoochi.compass.R
import com.diksoochi.compass.core.CompassDirection
import com.diksoochi.compass.data.AppSettings
import com.diksoochi.compass.ui.components.ButtonEmphasis
import com.diksoochi.compass.ui.components.ButtonGroup
import com.diksoochi.compass.ui.components.IconTextButton
import com.diksoochi.compass.ui.components.StatusCard
import com.diksoochi.compass.ui.components.WholeWordsText
import com.diksoochi.compass.ui.language.LocalAppLanguage
import com.diksoochi.compass.ui.language.companionStringResource
import com.diksoochi.compass.ui.language.formatNumber
import com.diksoochi.compass.ui.language.pluralNumberResource
import com.diksoochi.compass.ui.language.inLanguage
import kotlin.math.max
import kotlin.math.min

@Composable
fun CompassScreen(
    viewModel: CompassViewModel,
    settings: AppSettings,
    onOpenCalibration: () -> Unit,
    onOpenHowTo: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val heading = rememberDialHeading(viewModel.headingDegrees)
    val active = state as? CompassUiState.Active

    DirectionFeedback(active?.settledDirection, settings.hapticsEnabled, settings.soundEnabled)

    val header: @Composable () -> Unit = { Header(onOpenSettings) }
    val actions: @Composable () -> Unit = {
        Actions(
            onOpenCalibration = onOpenCalibration.takeIf { state != CompassUiState.SensorMissing },
            onOpenHowTo = onOpenHowTo,
        )
    }
    val direction: @Composable () -> Unit = { DirectionName((state as? CompassUiState.Active)?.direction) }
    val status: @Composable () -> Unit = {
        StatusCard(state, onClick = onOpenCalibration.takeIf { active != null })
    }
    val language = LocalAppLanguage.current
    val dialNumbers = remember(language) { DIAL_NUMBERS.map(language::formatNumber) }
    val dial: @Composable () -> Unit = {
        CompassDial(
            heading = heading,
            degrees = active?.let { language.formatNumber(it.degrees) },
            labels = DialLabels(
                north = stringResource(R.string.direction_north),
                east = stringResource(R.string.direction_east),
                south = stringResource(R.string.direction_south),
                west = stringResource(R.string.direction_west),
                numbers = dialNumbers,
                degreesUnit = stringResource(R.string.degrees),
            ),
            description = if (active != null) {
                pluralNumberResource(
                    R.plurals.compass_description,
                    active.degrees,
                    stringResource(active.direction.nameRes),
                    active.degrees,
                )
            } else {
                stringResource(R.string.app_name)
            },
        )
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        when {
            state == CompassUiState.SensorMissing -> SensorMissingLayout(header, actions)
            maxWidth > maxHeight && maxWidth >= MIN_WIDTH_FOR_TWO_COLUMNS -> WideLayout(header, direction, dial, status, actions)
            else -> TallLayout(header, direction, dial, status, actions)
        }
    }
}

/**
 * The app's name and the settings button. When there is little room, because the name is long, the phone
 * narrow or the system font large, the name shrinks, and rather than being cut off it is left out. The
 * button always keeps its size, and the dial its height.
 */
@Composable
private fun Header(onOpenSettings: () -> Unit) {
    val name = stringResource(R.string.app_name)
    val style = MaterialTheme.typography.headlineLarge
    val textMeasurer = rememberTextMeasurer()
    Layout(
        contents = listOf(
            {
                BasicText(
                    text = name,
                    style = style.copy(color = MaterialTheme.colorScheme.onBackground),
                    maxLines = 1,
                    autoSize = TextAutoSize.StepBased(SMALLEST_NAME, style.fontSize),
                    modifier = Modifier.semantics { heading() },
                )
            },
            {
                IconTextButton(
                    text = stringResource(R.string.settings),
                    icon = R.drawable.ic_settings,
                    onClick = onOpenSettings,
                    emphasis = ButtonEmphasis.OUTLINED,
                    minHeight = 52.dp,
                )
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) { (nameM, buttonM), constraints ->
        val width = constraints.maxWidth
        val button = buttonM.first().measure(Constraints(maxWidth = width))
        val room = width - button.width - 12.dp.roundToPx()
        val needed = textMeasurer.measure(name, style.copy(fontSize = SMALLEST_NAME)).size.width
        val title = if (needed <= room) nameM.first().measure(Constraints(maxWidth = room)) else null
        val height = max(button.height, title?.height ?: 0)
        layout(width, height) {
            title?.placeRelative(0, (height - title.height) / 2)
            button.placeRelative(width - button.width, (height - button.height) / 2)
        }
    }
}

private val SMALLEST_NAME = 16.sp

/** The small line "your direction" above the name of the direction. */
@Composable
private fun DirectionCaption() {
    Text(
        text = stringResource(R.string.your_direction),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** The answer to "which way am I facing?", in the largest type on the screen. */
@Composable
private fun DirectionName(direction: CompassDirection?) {
    val colors = MaterialTheme.colorScheme
    Crossfade(direction, animationSpec = tween(180), label = "direction") { shown ->
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FittedLine(
                text = if (shown != null) stringResource(shown.nameRes) else "…",
                style = MaterialTheme.typography.displayLarge.copy(color = colors.primary),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
            Text(
                text = if (shown != null) companionStringResource(shown.nameRes) else "",
                style = MaterialTheme.typography.bodyMedium.inLanguage(LocalAppLanguage.current.companion),
                color = colors.onSurfaceVariant,
            )
        }
    }
}

/** One line that shrinks rather than breaking a word when the system font size is very large. */
@Composable
private fun FittedLine(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        style = style.copy(textAlign = TextAlign.Center),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = style.fontSize),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun Actions(onOpenCalibration: (() -> Unit)?, onOpenHowTo: () -> Unit) {
    val textStyle = MaterialTheme.typography.labelLarge.copy(fontSize = 17.sp)
    // Narrow, so that both buttons fit side by side on more phones; spare room is shared out anyway.
    val padding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ButtonGroup {
        if (onOpenCalibration != null) {
            IconTextButton(
                text = stringResource(R.string.calibration),
                icon = R.drawable.ic_figure_eight,
                onClick = onOpenCalibration,
                textStyle = textStyle,
                contentPadding = padding,
            )
        }
        IconTextButton(
            text = stringResource(R.string.how_to_use),
            icon = R.drawable.ic_help,
            onClick = onOpenHowTo,
            emphasis = ButtonEmphasis.OUTLINED,
            textStyle = textStyle,
            contentPadding = padding,
        )
    }
}

/**
 * Keeps the buttons at the bottom of the screen. Only [content] scrolls when a small phone or large text
 * leaves too little room, so nobody has to discover that there are more buttons further down.
 */
@Composable
private fun ButtonsAtBottom(actions: @Composable () -> Unit, content: @Composable (Modifier) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        content(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()))
        Box(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 10.dp)) { actions() }
    }
}

/**
 * Portrait layout. Everything else is measured first and the dial takes all the height that is left,
 * up to the full width. On a small phone the caption makes room for the dial. If there is still too
 * little, the dial keeps a readable minimum size and the part above the buttons scrolls.
 */
@Composable
private fun TallLayout(
    header: @Composable () -> Unit,
    direction: @Composable () -> Unit,
    dial: @Composable () -> Unit,
    status: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) = ButtonsAtBottom(actions) { modifier ->
    Layout(
        contents = listOf(header, { DirectionCaption() }, direction, dial, status),
        modifier = modifier,
    ) { (headerM, captionM, directionM, dialM, statusM), constraints ->
        val side = 20.dp.roundToPx()
        val dialSide = 4.dp.roundToPx()
        val edge = 10.dp.roundToPx()
        val minGap = 8.dp.roundToPx()
        val width = constraints.maxWidth
        val textConstraints = Constraints(minWidth = width - 2 * side, maxWidth = width - 2 * side)

        val headerP = headerM.first().measure(textConstraints)
        val captionP = captionM.first().measure(textConstraints)
        val directionP = directionM.first().measure(textConstraints)
        val statusP = statusM.first().measure(textConstraints)

        // Inside a scrolling parent the minimum height is the height of the visible part.
        val viewport = constraints.minHeight
        val room = viewport - edge - headerP.height - directionP.height - statusP.height
        val hasCaption = room - captionP.height - 4 * minGap >= DIAL_SIZE_BEFORE_CAPTION.roundToPx()
        val roomForDial = if (hasCaption) room - captionP.height else room

        val widest = width - 2 * dialSide
        val smallest = min(MIN_DIAL_SIZE.roundToPx(), widest)
        val dialSize = (roomForDial - 4 * minGap).coerceIn(smallest, widest)
        val dialP = dialM.first().measure(Constraints.fixed(dialSize, dialSize))

        val gap = max(minGap, (roomForDial - dialSize) / 4)
        val height = viewport - roomForDial + dialSize + 4 * gap

        layout(width, max(viewport, height)) {
            var y = edge
            fun place(placeable: Placeable, gapBelow: Int = gap) {
                placeable.placeRelative((width - placeable.width) / 2, y)
                y += placeable.height + gapBelow
            }
            place(headerP)
            if (hasCaption) place(captionP, gapBelow = 0)
            place(directionP)
            place(dialP)
            place(statusP)
        }
    }
}

/** Leaves room for everything else on a phone with a 5-inch screen, 360 × 640 dp including its button bar. */
private val MIN_DIAL_SIZE = 200.dp

/** A dial smaller than this needs the room of the caption more than the reader needs the caption. */
private val DIAL_SIZE_BEFORE_CAPTION = 260.dp

/** Half the screen of a phone can be wider than it is high, but is too narrow for two columns. */
private val MIN_WIDTH_FOR_TWO_COLUMNS = 600.dp

/** Tablets and unfolded phones held sideways: dial on one side, words and buttons on the other. */
@Composable
private fun WideLayout(
    header: @Composable () -> Unit,
    direction: @Composable () -> Unit,
    dial: @Composable () -> Unit,
    status: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1.15f).fillMaxHeight(), contentAlignment = Alignment.Center) { dial() }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            header()
            Column {
                DirectionCaption()
                direction()
            }
            status()
            actions()
        }
    }
}

/** Shown instead of the dial: a compass that cannot point anywhere should not look like one. */
@Composable
private fun SensorMissingLayout(
    header: @Composable () -> Unit,
    actions: @Composable () -> Unit,
) = ButtonsAtBottom(actions) { modifier ->
    Column(modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
        header()
        Spacer(Modifier.weight(1f))
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                painterResource(R.drawable.ic_sensors_off),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(88.dp),
            )
            WholeWordsText(
                text = stringResource(R.string.sensor_missing),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.sensor_missing_detail),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(Modifier.weight(1f))
    }
}
