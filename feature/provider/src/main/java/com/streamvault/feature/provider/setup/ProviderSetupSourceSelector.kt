package com.streamvault.feature.provider.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.streamvault.core.ui.design.BrowseColors
import com.streamvault.core.ui.design.BrowseShapes
import com.streamvault.core.ui.design.selectableFocusBorder
import com.streamvault.core.ui.design.selectableSurfaceColors
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.feature.provider.R

internal enum class SourceType { XTREAM, STALKER, M3U_URL, M3U_FILE, JELLYFIN }

@Composable
internal fun SourceTypeTabRow(
    sourceType: SourceType,
    isEditing: Boolean,
    showXtream: Boolean,
    showStalker: Boolean,
    onSelect: (SourceType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if ((!isEditing && showXtream) || (isEditing && sourceType == SourceType.XTREAM)) {
            TabButton(
                text = androidx.compose.ui.res.stringResource(R.string.setup_xtream),
                isSelected = sourceType == SourceType.XTREAM,
                onClick = { if (!isEditing) onSelect(SourceType.XTREAM) }
            )
        }
        if ((!isEditing && showStalker) || (isEditing && sourceType == SourceType.STALKER)) {
            TabButton(
                text = androidx.compose.ui.res.stringResource(R.string.setup_stalker),
                isSelected = sourceType == SourceType.STALKER,
                onClick = { if (!isEditing) onSelect(SourceType.STALKER) }
            )
        }
        if (isEditing && sourceType == SourceType.M3U_URL) {
            TabButton(
                text = androidx.compose.ui.res.stringResource(R.string.setup_tab_url),
                isSelected = sourceType == SourceType.M3U_URL,
                onClick = { if (!isEditing) onSelect(SourceType.M3U_URL) }
            )
        }
        if (isEditing && sourceType == SourceType.M3U_FILE) {
            TabButton(
                text = androidx.compose.ui.res.stringResource(R.string.setup_tab_file),
                isSelected = sourceType == SourceType.M3U_FILE,
                onClick = { if (!isEditing) onSelect(SourceType.M3U_FILE) }
            )
        }
        if (isEditing && sourceType == SourceType.JELLYFIN) {
            TabButton(
                text = androidx.compose.ui.res.stringResource(R.string.setup_tab_jellyfin),
                isSelected = sourceType == SourceType.JELLYFIN,
                onClick = { if (!isEditing) onSelect(SourceType.JELLYFIN) }
            )
        }
    }
}

@Composable
private fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val labelColor = if (isSelected) BrowseColors.OnSelectedContainer else BrowseColors.TextPrimary
    TvClickableSurface(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 48.dp),
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = if (isSelected) selectableSurfaceColors(true) else com.streamvault.core.ui.design.secondarySurfaceColors(),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = labelColor
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = labelColor
            )
        }
    }
}
