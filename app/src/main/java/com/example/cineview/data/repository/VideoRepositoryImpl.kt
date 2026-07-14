package com.example.cineview.data.repository

import com.example.cineview.data.local.MediaStoreManager
import com.example.cineview.data.local.db.VideoDao
import com.example.cineview.data.local.db.toDomain
import com.example.cineview.data.local.db.toEntity
import com.example.cineview.domain.model.Video
import com.example.cineview.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepositoryImpl @Inject constructor(
    private val videoDao: VideoDao,
    private val mediaStoreManager: MediaStoreManager
) : VideoRepository {

    override fun getVideos(): Flow<List<Video>> {
        return videoDao.getAllVideos().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getHistory(): Flow<List<Video>> {
        return videoDao.getAllHistory().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getFavoriteVideos(): Flow<List<Video>> {
        return videoDao.getFavoriteVideos().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getVideosByFolder(folderId: String): Flow<List<Video>> {
        return videoDao.getVideosByFolder(folderId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getVideoById(id: Long): Flow<Video?> {
        return videoDao.getVideoById(id).map { it?.toDomain() }
    }

    override suspend fun updatePlaybackPosition(id: Long, position: Long) {
        videoDao.updatePlaybackPosition(id, position, System.currentTimeMillis())
    }

    override suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        videoDao.updateFavorite(id, isFavorite)
    }

    override suspend fun renameVideo(id: Long, newTitle: String) {
        videoDao.renameVideo(id, newTitle)
    }

    override suspend fun deleteVideo(video: Video) {
        // In a real app, you would also delete the file from storage here if requested
        videoDao.deleteVideo(video.toEntity())
    }

    override suspend fun refreshVideos() {
        val videos = mediaStoreManager.fetchVideos()
        videoDao.clearAll()
        videoDao.insertVideos(videos)
    }
}
