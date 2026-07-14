package com.example.cineview.domain.usecase

import com.example.cineview.domain.repository.VideoRepository
import javax.inject.Inject

class RenameVideoUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    suspend operator fun invoke(id: Long, newTitle: String) = repository.renameVideo(id, newTitle)
}
