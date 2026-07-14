package com.example.cineview.ui.screens.library

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineview.domain.model.Video
import com.example.cineview.domain.usecase.DeleteVideoUseCase
import com.example.cineview.domain.usecase.GetVideosByFolderUseCase
import com.example.cineview.domain.usecase.RenameVideoUseCase
import com.example.cineview.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FolderDetailViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getVideosByFolderUseCase: GetVideosByFolderUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val renameVideoUseCase: RenameVideoUseCase,
    private val deleteVideoUseCase: DeleteVideoUseCase
) : ViewModel() {

    private val folderId: String = checkNotNull(savedStateHandle["folderId"])
    val folderName: String = checkNotNull(savedStateHandle["folderName"])

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val videosState: StateFlow<List<Video>> = combine(
        getVideosByFolderUseCase(folderId),
        _searchQuery
    ) { videos, query ->
        if (query.isEmpty()) {
            videos
        } else {
            videos.filter { it.title.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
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
}
