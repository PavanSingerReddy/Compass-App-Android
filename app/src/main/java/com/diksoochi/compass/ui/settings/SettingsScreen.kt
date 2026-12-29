package com.diksoochi.compass.ui.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.diksoochi.compass.R
import com.diksoochi.compass.data.AppLanguage
import com.diksoochi.compass.data.AppSettings
import com.diksoochi.compass.data.Edition
import com.diksoochi.compass.data.ThemeMode
import com.diksoochi.compass.ui.components.SubScreen
import com.diksoochi.compass.ui.components.WholeWordsText
import com.diksoochi.compass.ui.language.inLanguage
import com.diksoochi.compass.ui.language.nameRes

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    SubScreen(title = stringResource(R.string.settings), onBack = onBack) {
        SectionTitle(stringResource(R.string.language))
        ChoiceGroup {
            for (language in Edition.languages) {
                Choice(
                    text = stringResource(language.nameRes),
                    icon = R.drawable.ic_language,
                    selected = settings.language == language,
                    onSelect = { onLanguageChange(language) },
                    textStyle = MaterialTheme.typography.titleMedium.inLanguage(language),
                )
            }
        }

        SectionTitle(stringResource(R.string.theme))
        ChoiceGroup {
            Choice(
                text = stringResource(R.string.theme_light),
                icon = R.drawable.ic_light_mode,
                selected = settings.themeMode == ThemeMode.LIGHT,
                onSelect = { onThemeChange(ThemeMode.LIGHT) },
            )
            Choice(
                text = stringResource(R.string.theme_dark),
                icon = R.drawable.ic_dark_mode,
                selected = settings.themeMode == ThemeMode.DARK,
                onSelect = { onThemeChange(ThemeMode.DARK) },
            )
            Choice(
                text = stringResource(R.string.theme_system),
                icon = R.drawable.ic_smartphone,
                selected = settings.themeMode == ThemeMode.SYSTEM,
                onSelect = { onThemeChange(ThemeMode.SYSTEM) },
            )
        }

        SectionTitle(stringResource(R.string.direction_alerts))
        ToggleRow(
            title = stringResource(R.string.haptics),
            detail = stringResource(R.string.haptics_detail),
            icon = R.drawable.ic_vibration,
            checked = settings.hapticsEnabled,
            onCheckedChange = onHapticsChange,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        ToggleRow(
            title = stringResource(R.string.sound),
            detail = stringResource(R.string.sound_detail),
            icon = R.drawable.ic_volume_up,
            checked = settings.soundEnabled,
            onCheckedChange = onSoundChange,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(role = Role.Button, onClick = onOpenAbout)
                .heightIn(min = 72.dp)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RowIcon(R.drawable.ic_info)
            WholeWordsText(
                text = stringResource(R.string.about),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            RowIcon(R.drawable.ic_chevron_right)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    WholeWordsText(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier
            .padding(top = 16.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

@Composable
private fun ChoiceGroup(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
    Spacer(Modifier.height(8.dp))
}

/** A large option. The chosen one is marked with a tick as well as with colour. */
@Composable
private fun Choice(
    text: String,
    @DrawableRes icon: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Surface(
        shape = shape,
        color = if (selected) colors.primaryContainer else Color.Transparent,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onBackground,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outline),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onSelect),
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 60.dp)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(28.dp))
            WholeWordsText(text, textStyle, Modifier.weight(1f))
            if (selected) {
                Icon(
                    painterResource(R.drawable.ic_check_circle),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    detail: String,
    @DrawableRes icon: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .heightIn(min = 80.dp)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon)
        Column(Modifier.weight(1f)) {
            WholeWordsText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            WholeWordsText(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            // The whole row is the touch target.
            onCheckedChange = null,
            thumbContent = if (checked) {
                {
                    Icon(
                        painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun RowIcon(@DrawableRes icon: Int) {
    Icon(
        painterResource(icon),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(28.dp),
    )
}
