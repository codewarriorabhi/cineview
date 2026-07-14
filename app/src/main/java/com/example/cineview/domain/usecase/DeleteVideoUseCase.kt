package com.example.cineview.domain.usecase

import com.example.cineview.domain.model.Video
import com.example.cineview.domain.repository.VideoRepository
import javax.inject.Inject

class DeleteVideoUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke(video: Video) = repository.deleteVideo(video)
}
