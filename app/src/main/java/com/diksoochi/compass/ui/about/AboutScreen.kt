package com.diksoochi.compass.ui.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.diksoochi.compass.BuildConfig
import com.diksoochi.compass.R
import com.diksoochi.compass.ui.components.SubScreen
import com.diksoochi.compass.ui.components.WholeWordsText
import com.diksoochi.compass.ui.theme.ForestGreen

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    SubScreen(title = stringResource(R.string.about), onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(128.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(ForestGreen),
                contentAlignment = Alignment.Center,
            ) {
                // Launcher art has wide safe margins; enlarging it crops them like a launcher does.
                Image(
                    painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.requiredSize(188.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            WholeWordsText(stringResource(R.string.app_name), typography.displayMedium, color = colors.primary)
            Text(
                stringResource(R.string.app_subtitle),
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            WholeWordsText(
                stringResource(R.string.about_description),
                style = typography.titleMedium,
                color = colors.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                style = typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        Section(stringResource(R.string.about_privacy_title), stringResource(R.string.about_privacy_body))
        Section(stringResource(R.string.about_north_title), stringResource(R.string.about_north_body))
        HorizontalDivider(color = colors.outlineVariant)
        Text(
            stringResource(R.string.about_font, stringResource(R.string.bundled_typefaces)),
            style = typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
private fun Section(title: String, body: String) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Column(Modifier.padding(vertical = 16.dp)) {
        WholeWordsText(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
