package com.example.cineview.data.local.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addVideoToPlaylist(crossRef: PlaylistVideoCrossRef)

    @Delete
    suspend fun removeVideoFromPlaylist(crossRef: PlaylistVideoCrossRef)

    @Transaction
    @Query("""
        SELECT * FROM videos 
        INNER JOIN playlist_video_cross_ref ON videos.id = playlist_video_cross_ref.videoId 
        WHERE playlist_video_cross_ref.playlistId = :playlistId
    """)
    fun getVideosInPlaylist(playlistId: Long): Flow<List<VideoEntity>>
}
