package com.example.cineview.domain.repository

import com.example.cineview.domain.model.Playlist
import com.example.cineview.domain.model.Video
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    fun getAllPlaylists(): Flow<List<Playlist>>
    suspend fun createPlaylist(name: String): Long
    suspend fun deletePlaylist(playlist: Playlist)
    suspend fun addVideoToPlaylist(playlistId: Long, videoId: Long)
    suspend fun removeVideoFromPlaylist(playlistId: Long, videoId: Long)
    fun getVideosInPlaylist(playlistId: Long): Flow<List<Video>>
}
