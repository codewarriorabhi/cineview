package com.example.cineview.domain.usecase

import com.example.cineview.domain.repository.VideoRepository
import javax.inject.Inject

class UpdatePlaybackPositionUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke(id: Long, position: Long) = repository.updatePlaybackPosition(id, position)
}
