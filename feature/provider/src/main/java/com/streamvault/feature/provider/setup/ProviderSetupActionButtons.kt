package com.streamvault.feature.provider.setup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.streamvault.core.ui.design.BrowseColors
import com.streamvault.core.ui.design.BrowseShapes
import com.streamvault.core.ui.design.contentOnColor
import com.streamvault.core.ui.design.secondarySurfaceColors
import com.streamvault.core.ui.design.selectableFocusBorder
import com.streamvault.core.ui.interaction.TvClickableSurface

@Composable
internal fun ActionButton(
    text: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val containerColor = if (!isLoading) BrowseColors.Brand else BrowseColors.ControlContainer
    val focusedContainerColor = if (!isLoading) BrowseColors.BrandStrong else BrowseColors.SurfaceAccent
    val labelColor = if (!isLoading) BrowseColors.OnPrimary else BrowseColors.TextDisabled
    val focusedLabelColor = if (!isLoading) contentOnColor(BrowseColors.BrandStrong) else BrowseColors.TextPrimary

    TvClickableSurface(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = containerColor,
            focusedContainerColor = focusedContainerColor,
            contentColor = labelColor,
            focusedContentColor = focusedLabelColor,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None),
        border = selectableFocusBorder(BrowseShapes.Control)
    ) {
        ButtonContent(text = text, isLoading = isLoading, contentColor = labelColor, spinnerColor = BrowseColors.Brand)
    }
}

@Composable
internal fun SmallActionButton(
    text: String,
    isLoading: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TvClickableSurface(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = secondarySurfaceColors(),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None),
        border = selectableFocusBorder(BrowseShapes.Control)
    ) {
        ButtonContent(
            text = text,
            isLoading = isLoading,
            contentColor = BrowseColors.TextPrimary,
            spinnerColor = BrowseColors.Brand
        )
    }
}

@Composable
private fun ButtonContent(
    text: String,
    isLoading: Boolean,
    contentColor: androidx.compose.ui.graphics.Color,
    spinnerColor: androidx.compose.ui.graphics.Color,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = spinnerColor
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
