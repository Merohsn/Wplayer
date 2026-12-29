package dev.wplayer.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.wplayer.app.R
import dev.wplayer.app.data.model.AccentColor

/** The accent colour choice: one swatch per accent, six to a row. */
@Composable
fun AccentRow(selected: AccentColor, onSelect: (AccentColor) -> Unit) {
    ListItem(
        headlineContent = { Text(stringResource(R.string.settings_accent)) },
        supportingContent = {
            Column {
                Text(stringResource(R.string.settings_accent_hint))
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(top = 10.dp),
                ) {
                    AccentColor.entries.chunked(6).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { accent ->
                                val name = stringResource(accent.label())
                                val isSelected = accent == selected
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(accent.argb))
                                        .then(
                                            if (isSelected) {
                                                Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .clickable { onSelect(accent) }
                                        .semantics { contentDescription = name },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}

/** The accent's name, for the swatch's accessibility label. */
private fun AccentColor.label(): Int = when (this) {
    AccentColor.VIOLET -> R.string.accent_violet
    AccentColor.BLUE -> R.string.accent_blue
    AccentColor.TEAL -> R.string.accent_teal
    AccentColor.GREEN -> R.string.accent_green
    AccentColor.LIME -> R.string.accent_lime
    AccentColor.AMBER -> R.string.accent_amber
    AccentColor.ORANGE -> R.string.accent_orange
    AccentColor.RED -> R.string.accent_red
    AccentColor.PINK -> R.string.accent_pink
    AccentColor.MAGENTA -> R.string.accent_magenta
    AccentColor.INDIGO -> R.string.accent_indigo
    AccentColor.SLATE -> R.string.accent_slate
}
