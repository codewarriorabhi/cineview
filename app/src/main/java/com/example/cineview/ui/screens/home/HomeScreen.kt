package com.example.cineview.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cineview.R
import com.example.cineview.domain.model.Folder
import com.example.cineview.domain.model.Video
import com.example.cineview.ui.components.FolderItem
import com.example.cineview.ui.components.VideoGridItem
import com.example.cineview.ui.components.VideoListItem
import com.example.cineview.ui.components.VideoOptionsBottomSheet
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onVideoClick: (Video) -> Unit,
    onSettingsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onFolderClick: (Folder) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    var selectedVideo by remember { mutableStateOf<Video?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Video?>(null) }
    var showRenameDialog by remember { mutableStateOf<Video?>(null) }
    var showInfoDialog by remember { mutableStateOf<Video?>(null) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_app_logo),
                                contentDescription = null,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CINEVIEW",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onHistoryClick) {
                            Icon(Icons.Default.History, contentDescription = "History")
                        }
                        IconButton(onClick = onFavoritesClick) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorites")
                        }
                        IconButton(onClick = { 
                            val nextMode = when(uiState.viewMode) {
                                ViewMode.LIST -> ViewMode.GRID
                                ViewMode.GRID -> ViewMode.FOLDER
                                ViewMode.FOLDER -> ViewMode.LIST
                            }
                            viewModel.onViewModeChange(nextMode)
                        }) {
                            Icon(
                                imageVector = when(uiState.viewMode) {
                                    ViewMode.LIST -> Icons.Default.GridView
                                    ViewMode.GRID -> Icons.Default.Folder
                                    ViewMode.FOLDER -> Icons.Default.List
                                },
                                contentDescription = "Switch View"
                            )
                        }
                        IconButton(onClick = onSettingsClick) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
                
                TextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search videos...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
        },
        snackbarHost = {
            uiState.error?.let { error ->
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { viewModel.refresh() }) {
                            Text("Retry")
                        }
                    }
                ) {
                    Text(error)
                }
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                when (uiState.viewMode) {
                    ViewMode.LIST -> {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(uiState.videos) { video ->
                                VideoListItem(
                                    video = video,
                                    onClick = onVideoClick,
                                    onLongClick = { selectedVideo = it }
                                )
                            }
                        }
                    }
                    ViewMode.GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(160.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(uiState.videos) { video ->
                                VideoGridItem(
                                    video = video,
                                    onClick = onVideoClick,
                                    onLongClick = { selectedVideo = it }
                                )
                            }
                        }
                    }
                    ViewMode.FOLDER -> {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(uiState.folders) { folder ->
                                FolderItem(
                                    folder = folder,
                                    onClick = { onFolderClick(it) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sheet for Video Options
        selectedVideo?.let { video ->
            VideoOptionsBottomSheet(
                video = video,
                onDismiss = { selectedVideo = null },
                onPlay = { onVideoClick(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onRename = { showRenameDialog = it },
                onInfo = { showInfoDialog = it },
                onCopy = { /* TODO */ },
                onCut = { /* TODO */ },
                onDelete = { showDeleteDialog = it }
            )
        }

        // Delete Confirmation Dialog
        showDeleteDialog?.let { video ->
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text("Delete Video") },
                text = { Text("Are you sure you want to delete '${video.title}'? This action cannot be undone.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteVideo(video)
                        showDeleteDialog = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Rename Dialog
        showRenameDialog?.let { video ->
            var newName by remember { mutableStateOf(video.title) }
            AlertDialog(
                onDismissRequest = { showRenameDialog = null },
                title = { Text("Rename Video") },
                text = {
                    TextField(
                        value = newName,
                        onValueChange = { newName = it },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.renameVideo(video, newName)
                            showRenameDialog = null
                        }
                    }) {
                        Text("Rename")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameDialog = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Information Dialog
        showInfoDialog?.let { video ->
            AlertDialog(
                onDismissRequest = { showInfoDialog = null },
                title = { Text("Video Information") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoItem("Name", video.title)
                        InfoItem("Path", video.path)
                        InfoItem("Size", formatSize(video.size))
                        InfoItem("Duration", formatDuration(video.duration))
                        InfoItem("Resolution", "${video.width} x ${video.height}")
                        InfoItem("Format", video.mimeType)
                        InfoItem("Added", formatDate(video.dateAdded))
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = null }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}

@Composable
private fun InfoItem(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%02d:%02d".format(minutes, seconds)
}

private fun formatSize(bytes: Long): String {
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1 -> "%.1f GB".format(gb)
        mb >= 1 -> "%.1f MB".format(mb)
        else -> "%.1f KB".format(kb)
    }
}

private fun formatDate(timestamp: Long): String {
    val date = Date(timestamp * 1000)
    return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(date)
}
