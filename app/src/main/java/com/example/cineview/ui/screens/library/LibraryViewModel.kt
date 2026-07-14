package com.example.cineview.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineview.domain.model.Video
import com.example.cineview.domain.usecase.GetFavoriteVideosUseCase
import com.example.cineview.domain.usecase.GetHistoryUseCase
import com.example.cineview.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val getHistoryUseCase: GetHistoryUseCase,
    private val getFavoriteVideosUseCase: GetFavoriteVideosUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    val historyState: StateFlow<List<Video>> = getHistoryUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesState: StateFlow<List<Video>> = getFavoriteVideosUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onToggleFavorite(video: Video) {
        viewModelScope.launch {
            toggleFavoriteUseCase(video.id, !video.isFavorite)
        }
    }
}
