package com.streamvault.feature.provider.setup

import com.streamvault.core.ui.design.BrowseColors
import com.streamvault.core.ui.design.BrowseShapes
import com.streamvault.core.ui.design.secondarySurfaceColors
import com.streamvault.core.ui.design.selectableFocusBorder
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.Glow
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.streamvault.feature.provider.R
import com.streamvault.core.ui.components.dialogs.PremiumDialog
import com.streamvault.core.ui.components.dialogs.PremiumDialogFooterButton
import com.streamvault.core.ui.interaction.TvClickableSurface
import com.streamvault.core.ui.design.browse.*
import com.streamvault.domain.manager.DriveBackupSnapshot

@Composable
internal fun ImportOptionsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    TvClickableSurface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = text },
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        colors = secondarySurfaceColors(),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.SettingsBackupRestore,
                contentDescription = null,
                modifier = Modifier.size(if (compact) 18.dp else 22.dp),
                tint = BrowseColors.TextPrimary
            )
            Spacer(modifier = Modifier.width(if (compact) 6.dp else 8.dp))
            Text(
                text = text,
                style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                color = BrowseColors.TextPrimary
            )
        }
    }
}

@Composable
internal fun ImportOptionsDialog(
    isImportingBackup: Boolean,
    driveSignedIn: Boolean,
    onDismiss: () -> Unit,
    onImportBackup: () -> Unit,
    onImportFromDrive: () -> Unit,
    onDriveSignIn: () -> Unit
) {
    PremiumDialog(
        title = stringResource(R.string.settings_backup_restore),
        subtitle = stringResource(R.string.settings_restore_subtitle),
        onDismissRequest = onDismiss,
        widthFraction = 0.34f,
        heightFraction = null,
        bodyHeightFraction = 0.28f,
        content = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                ImportDialogActionButton(
                    text = stringResource(R.string.setup_import_backup),
                    isLoading = isImportingBackup,
                    onClick = onImportBackup
                )
            }
        },
        footer = {
            PremiumDialogFooterButton(
                label = stringResource(R.string.add_group_cancel),
                onClick = onDismiss
            )
        }
    )
}

@Composable
internal fun DriveBackupSnapshotChoiceDialog(
    snapshots: List<DriveBackupSnapshot>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    PremiumDialog(
        title = stringResource(R.string.settings_drive_choose_backup_title),
        subtitle = stringResource(R.string.settings_drive_choose_backup_subtitle),
        onDismissRequest = onDismiss,
        widthFraction = 0.52f,
        heightFraction = 0.82f,
        bodyHeightFraction = 0.64f,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                snapshots.forEach { snapshot ->
                    SmallActionButton(
                        text = snapshot.fileName,
                        isLoading = false,
                        onClick = { onSelect(snapshot.id) },
                    )
                    Text(
                        text = formatDriveSnapshotDetails(snapshot),
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface.copy(alpha = 0.72f),
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        },
        footer = {
            PremiumDialogFooterButton(
                label = stringResource(R.string.settings_drive_cancel_backup_choice),
                onClick = onDismiss,
            )
        },
    )
}

private fun formatDriveSnapshotDetails(snapshot: DriveBackupSnapshot): String {
    val date = snapshot.modifiedAtMs?.let {
        java.text.DateFormat.getDateTimeInstance(
            java.text.DateFormat.SHORT,
            java.text.DateFormat.SHORT,
        ).format(java.util.Date(it))
    } ?: "Date unavailable"
    val size = if (snapshot.sizeBytes > 0L) "${snapshot.sizeBytes / 1024L} KB" else "Size unavailable"
    return "$date · $size"
}

@Composable
private fun ImportDialogActionButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth(0.72f)) {
        SmallActionButton(
            text = text,
            isLoading = isLoading,
            onClick = onClick
        )
    }
}

// ??? FileSelectorCard ?????????????????????????????????????????????????????????

@Composable
internal fun FileSelectorCard(
    fileName: String?,
    fileSelectedHint: String,
    emptySelectionTitle: String,
    emptySelectionHint: String,
    onClick: () -> Unit
) {
    TvClickableSurface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(80.dp),
        shape = ClickableSurfaceDefaults.shape(BrowseShapes.Control),
        border = selectableFocusBorder(BrowseShapes.Control),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.0f),
        glow = ClickableSurfaceDefaults.glow(focusedGlow = Glow.None),
        colors = secondarySurfaceColors()
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (fileName != null) {
                Text(text = fileName, style = MaterialTheme.typography.bodyLarge, color = BrowseColors.TextPrimary, textAlign = TextAlign.Center)
                Text(text = fileSelectedHint, style = MaterialTheme.typography.bodySmall, color = BrowseColors.TextSecondary)
            } else {
                Text(text = emptySelectionTitle, style = MaterialTheme.typography.bodyLarge, color = BrowseColors.TextPrimary)
                Text(text = emptySelectionHint, style = MaterialTheme.typography.bodySmall, color = BrowseColors.TextSecondary)
            }
        }
    }
}
