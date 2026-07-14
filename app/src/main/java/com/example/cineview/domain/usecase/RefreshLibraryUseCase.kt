package com.example.cineview.domain.usecase

import com.example.cineview.domain.repository.VideoRepository
import javax.inject.Inject

class RefreshLibraryUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke() = repository.refreshVideos()
}
