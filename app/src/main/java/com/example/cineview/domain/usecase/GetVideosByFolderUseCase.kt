package com.example.cineview.domain.usecase

import com.example.cineview.domain.model.Video
import com.example.cineview.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetVideosByFolderUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    operator fun invoke(folderId: String): Flow<List<Video>> = repository.getVideosByFolder(folderId)
}
