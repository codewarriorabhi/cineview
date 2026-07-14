package com.example.cineview.ui.screens.home

import com.example.cineview.domain.model.Folder
import com.example.cineview.domain.model.SortOrder
import com.example.cineview.domain.model.Video

enum class ViewMode {
    LIST, GRID, FOLDER
}

data class HomeUiState(
    val videos: List<Video> = emptyList(),
    val folders: List<Folder> = emptyList(),
    val recentVideos: List<Video> = emptyList(),
    val viewMode: ViewMode = ViewMode.LIST,
    val sortOrder: SortOrder = SortOrder.DATE_ADDED_NEWEST,
    val searchQuery: String = "",
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)
