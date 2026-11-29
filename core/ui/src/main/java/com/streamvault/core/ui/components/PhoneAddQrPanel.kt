package com.streamvault.core.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Text
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.streamvault.core.ui.R
import com.streamvault.core.ui.design.BrowseColors
import com.streamvault.core.ui.design.BrowseShapes
import com.streamvault.core.ui.design.secondarySurfaceColors
import com.streamvault.core.ui.design.selectableFocusBorder
import com.streamvault.core.ui.interaction.TvButton
import com.streamvault.core.ui.interaction.TvClickableSurface
import kotlinx.coroutines.delay

@Composable
fun CopyableQrUrlRow(
    url: String,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var copied by remember(url) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2_500L)
            copied = false
        }
    }

    TvClickableSurface(
        onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(url, url))
            copied = true
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = secondarySurfaceColors(),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = url,
                    style = MaterialTheme.typography.bodySmall,
                    color = BrowseColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(if (copied) R.string.qr_url_copied else R.string.qr_url_tap_to_copy),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (copied) BrowseColors.Success else BrowseColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                contentDescription = stringResource(if (copied) R.string.qr_url_copied else R.string.qr_url_tap_to_copy),
                tint = if (copied) BrowseColors.Success else BrowseColors.TextPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun PhoneAddQrPanel(
    url: String?,
    title: String,
    description: String,
    status: String? = null,
    startLabel: String,
    stopLabel: String,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    val bitmap = remember(url) {
        url?.let { value ->
            runCatching {
                val matrix = QRCodeWriter().encode(value, BarcodeFormat.QR_CODE, 320, 320)
                Bitmap.createBitmap(320, 320, Bitmap.Config.ARGB_8888).apply {
                    for (y in 0 until 320) for (x in 0 until 320) {
                        setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                    }
                }
            }.getOrNull()
        }
    }
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, color = BrowseColors.TextPrimary)
        Text(description, color = BrowseColors.TextSecondary)
        if (status != null) Text(status, color = BrowseColors.TextSecondary)
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = title,
                modifier = Modifier.size(168.dp).background(androidx.compose.ui.graphics.Color.White).padding(8.dp),
            )
            url?.let { CopyableQrUrlRow(url = it) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TvButton(onClick = onStart) { Text(startLabel) }
            if (url != null) TvButton(onClick = onStop) { Text(stopLabel) }
        }
    }
}
