package com.example.cineview.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.cineview.domain.model.Video

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoOptionsBottomSheet(
    video: Video,
    onDismiss: () -> Unit,
    onPlay: (Video) -> Unit,
    onToggleFavorite: (Video) -> Unit,
    onRename: (Video) -> Unit,
    onInfo: (Video) -> Unit,
    onCopy: (Video) -> Unit,
    onCut: (Video) -> Unit,
    onDelete: (Video) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
            
            HorizontalDivider()

            BottomSheetItem(
                icon = Icons.Default.PlayArrow,
                text = "Play",
                onClick = {
                    onPlay(video)
                    onDismiss()
                }
            )

            BottomSheetItem(
                icon = if (video.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                text = if (video.isFavorite) "Remove from Favorites" else "Add to Favorites",
                onClick = {
                    onToggleFavorite(video)
                    onDismiss()
                }
            )

            BottomSheetItem(
                icon = Icons.Default.Edit,
                text = "Rename",
                onClick = {
                    onRename(video)
                    onDismiss()
                }
            )

            BottomSheetItem(
                icon = Icons.Default.Info,
                text = "Information",
                onClick = {
                    onInfo(video)
                    onDismiss()
                }
            )

            BottomSheetItem(
                icon = Icons.Default.ContentCopy,
                text = "Copy",
                onClick = {
                    onCopy(video)
                    onDismiss()
                }
            )

            BottomSheetItem(
                icon = Icons.Default.ContentCut,
                text = "Cut",
                onClick = {
                    onCut(video)
                    onDismiss()
                }
            )

            BottomSheetItem(
                icon = Icons.Default.Delete,
                text = "Delete",
                color = MaterialTheme.colorScheme.error,
                onClick = {
                    onDelete(video)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun BottomSheetItem(
    icon: ImageVector,
    text: String,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(text, color = color) },
        leadingContent = { Icon(icon, contentDescription = null, tint = color) },
        modifier = Modifier.clickable { onClick() }
    )
}
