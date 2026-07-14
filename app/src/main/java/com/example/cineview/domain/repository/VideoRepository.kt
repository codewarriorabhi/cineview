package com.example.cineview.domain.repository

import com.example.cineview.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    fun getVideos(): Flow<List<Video>>
    fun getHistory(): Flow<List<Video>>
    fun getFavoriteVideos(): Flow<List<Video>>
    fun getVideosByFolder(folderId: String): Flow<List<Video>>
    fun getVideoById(id: Long): Flow<Video?>
    suspend fun updatePlaybackPosition(id: Long, position: Long)
    suspend fun toggleFavorite(id: Long, isFavorite: Boolean)
    suspend fun renameVideo(id: Long, newTitle: String)
    suspend fun deleteVideo(video: Video)
    suspend fun refreshVideos()
}
