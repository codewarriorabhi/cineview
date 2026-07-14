package com.example.cineview.data.repository

import com.example.cineview.data.local.db.PlaylistDao
import com.example.cineview.data.local.db.PlaylistEntity
import com.example.cineview.data.local.db.PlaylistVideoCrossRef
import com.example.cineview.data.local.db.toDomain
import com.example.cineview.domain.model.Playlist
import com.example.cineview.domain.model.Video
import com.example.cineview.domain.repository.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao
) : PlaylistRepository {

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return playlistDao.getAllPlaylists().map { entities ->
            entities.map { Playlist(it.id, it.name, it.createdAt) }
        }
    }

    override suspend fun createPlaylist(name: String): Long {
        return playlistDao.insertPlaylist(PlaylistEntity(name = name))
    }

    override suspend fun deletePlaylist(playlist: Playlist) {
        playlistDao.deletePlaylist(PlaylistEntity(playlist.id, playlist.name, playlist.createdAt))
    }

    override suspend fun addVideoToPlaylist(playlistId: Long, videoId: Long) {
        playlistDao.addVideoToPlaylist(PlaylistVideoCrossRef(playlistId, videoId))
    }

    override suspend fun removeVideoFromPlaylist(playlistId: Long, videoId: Long) {
        playlistDao.removeVideoFromPlaylist(PlaylistVideoCrossRef(playlistId, videoId))
    }

    override fun getVideosInPlaylist(playlistId: Long): Flow<List<Video>> {
        return playlistDao.getVideosInPlaylist(playlistId).map { entities ->
            entities.map { it.toDomain() }
        }
    }
}
