package com.example.cineview.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineview.domain.model.Folder
import com.example.cineview.domain.model.SortOrder
import com.example.cineview.domain.model.Video
import com.example.cineview.domain.usecase.GetFoldersUseCase
import com.example.cineview.domain.usecase.GetHistoryUseCase
import com.example.cineview.domain.usecase.GetVideosUseCase
import com.example.cineview.domain.usecase.RefreshLibraryUseCase
import com.example.cineview.domain.usecase.ToggleFavoriteUseCase
import com.example.cineview.domain.usecase.RenameVideoUseCase
import com.example.cineview.domain.usecase.DeleteVideoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getVideosUseCase: GetVideosUseCase,
    private val getFoldersUseCase: GetFoldersUseCase,
    private val getHistoryUseCase: GetHistoryUseCase,
    private val refreshLibraryUseCase: RefreshLibraryUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val renameVideoUseCase: RenameVideoUseCase,
    private val deleteVideoUseCase: DeleteVideoUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _viewMode = MutableStateFlow(ViewMode.LIST)
    private val _sortOrder = MutableStateFlow(SortOrder.DATE_ADDED_NEWEST)
    private val _isRefreshing = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = combine(
        getVideosUseCase(),
        getFoldersUseCase(),
        getHistoryUseCase(),
        _searchQuery,
        _viewMode,
        _sortOrder,
        _isRefreshing,
        _error
    ) { args ->
        val videos = args[0] as? List<Video> ?: emptyList()
        val folders = args[1] as? List<Folder> ?: emptyList()
        val recent = args[2] as? List<Video> ?: emptyList()
        val query = args[3] as? String ?: ""
        val mode = args[4] as? ViewMode ?: ViewMode.LIST
        val sort = args[5] as? SortOrder ?: SortOrder.DATE_ADDED_NEWEST
        val refreshing = args[6] as? Boolean ?: false
        val error = args[7] as? String?

        val filteredVideos = if (query.isEmpty()) {
            videos
        } else {
            videos.filter { it.title.contains(query, ignoreCase = true) }
        }

        val sortedVideos = when (sort) {
            SortOrder.NAME_ASC -> filteredVideos.sortedBy { it.title }
            SortOrder.NAME_DESC -> filteredVideos.sortedByDescending { it.title }
            SortOrder.DATE_ADDED_NEWEST -> filteredVideos.sortedByDescending { it.dateAdded }
            SortOrder.DATE_ADDED_OLDEST -> filteredVideos.sortedBy { it.dateAdded }
            SortOrder.SIZE_LARGEST -> filteredVideos.sortedByDescending { it.size }
            SortOrder.SIZE_SMALLEST -> filteredVideos.sortedBy { it.size }
        }

        HomeUiState(
            videos = sortedVideos,
            folders = folders,
            recentVideos = recent,
            viewMode = mode,
            sortOrder = sort,
            searchQuery = query,
            isRefreshing = refreshing,
            isLoading = false,
            error = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    init {
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onViewModeChange(mode: ViewMode) {
        _viewMode.value = mode
    }

    fun onSortOrderChange(sort: SortOrder) {
        _sortOrder.value = sort
    }

    fun toggleFavorite(video: Video) {
        viewModelScope.launch {
            toggleFavoriteUseCase(video.id, !video.isFavorite)
        }
    }

    fun renameVideo(video: Video, newName: String) {
        viewModelScope.launch {
            renameVideoUseCase(video.id, newName)
        }
    }

    fun deleteVideo(video: Video) {
        viewModelScope.launch {
            deleteVideoUseCase(video)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                refreshLibraryUseCase()
                _error.value = null
            } catch (e: Exception) {
                _error.value = "Failed to refresh library: ${e.message}"
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
