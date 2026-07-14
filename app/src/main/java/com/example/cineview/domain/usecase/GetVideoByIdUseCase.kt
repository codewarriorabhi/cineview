package com.example.cineview.domain.usecase

import com.example.cineview.domain.model.Video
import com.example.cineview.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVideoByIdUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    operator fun invoke(id: Long): Flow<Video?> = repository.getVideoById(id)
}
