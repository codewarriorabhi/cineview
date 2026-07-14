package com.example.cineview.ui.screens.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.cineview.domain.model.Video
import com.example.cineview.ui.components.VideoListItem
import com.example.cineview.ui.components.VideoOptionsBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailScreen(
    onVideoClick: (Video) -> Unit,
    onBackClick: () -> Unit,
    viewModel: FolderDetailViewModel = hiltViewModel()
) {
    val videos by viewModel.videosState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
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
                    title = { Text(viewModel.folderName) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
                
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text("Search in ${viewModel.folderName}...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
        }
    ) { padding ->
        if (videos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(if (searchQuery.isEmpty()) "No videos in this folder" else "No matching videos found")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(videos) { video ->
                    VideoListItem(
                        video = video,
                        onClick = onVideoClick,
                        onLongClick = { selectedVideo = it }
                    )
                }
            }
        }

        // Reuse bottom sheet and dialogs logic (Simplified for now)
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
        
        // Add Rename/Delete/Info dialogs here too if needed, or extract to shared component
    }
}
