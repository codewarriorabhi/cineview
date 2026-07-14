package com.example.cineview.domain.usecase

import com.example.cineview.domain.model.Video
import com.example.cineview.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    operator fun invoke(): Flow<List<Video>> = repository.getHistory()
}
