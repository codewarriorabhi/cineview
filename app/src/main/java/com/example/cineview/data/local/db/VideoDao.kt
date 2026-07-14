package com.example.cineview.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoDao {
    @Query("SELECT * FROM videos ORDER BY dateAdded DESC")
    fun getAllVideos(): Flow<List<VideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)

    @Query("SELECT * FROM videos WHERE lastPlayedTime > 0 ORDER BY lastPlayedTime DESC")
    fun getAllHistory(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE isFavorite = 1 ORDER BY title ASC")
    fun getFavoriteVideos(): Flow<List<VideoEntity>>

    @Query("SELECT * FROM videos WHERE id = :id")
    fun getVideoById(id: Long): Flow<VideoEntity?>

    @Query("SELECT * FROM videos WHERE folderId = :folderId ORDER BY dateAdded DESC")
    fun getVideosByFolder(folderId: String): Flow<List<VideoEntity>>

    @Query("UPDATE videos SET lastPlayedPosition = :position, lastPlayedTime = :time WHERE id = :id")
    suspend fun updatePlaybackPosition(id: Long, position: Long, time: Long)

    @Query("UPDATE videos SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE videos SET title = :newTitle WHERE id = :id")
    suspend fun renameVideo(id: Long, newTitle: String)

    @Delete
    suspend fun deleteVideo(video: VideoEntity)

    @Query("DELETE FROM videos")
    suspend fun clearAll()

    @Query("SELECT DISTINCT folderId, folderName, path FROM videos")
    fun getDistinctFolders(): Flow<List<FolderSummary>>
}

data class FolderSummary(
    val folderId: String,
    val folderName: String,
    val path: String
)

