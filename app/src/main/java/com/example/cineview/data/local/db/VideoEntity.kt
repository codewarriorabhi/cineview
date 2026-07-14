package com.example.cineview.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.cineview.domain.model.Video

@Entity(tableName = "videos")
data class VideoEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val uri: String,
    val duration: Long,
    val size: Long,
    val path: String,
    val mimeType: String,
    val dateAdded: Long,
    val folderId: String,
    val folderName: String,
    val lastPlayedPosition: Long = 0L,
    val lastPlayedTime: Long = 0L,
    val totalWatchTime: Long = 0L,
    val playCount: Int = 0,
    val isFavorite: Boolean = false,
    val width: Int = 0,
    val height: Int = 0
)

fun VideoEntity.toDomain() = Video(
    id = id,
    title = title,
    uri = android.net.Uri.parse(uri),
    duration = duration,
    size = size,
    path = path,
    mimeType = mimeType,
    dateAdded = dateAdded,
    folderId = folderId,
    folderName = folderName,
    lastPlayedPosition = lastPlayedPosition,
    lastPlayedTime = lastPlayedTime,
    totalWatchTime = totalWatchTime,
    playCount = playCount,
    isFavorite = isFavorite,
    width = width,
    height = height
)

fun Video.toEntity() = VideoEntity(
    id = id,
    title = title,
    uri = uri.toString(),
    duration = duration,
    size = size,
    path = path,
    mimeType = mimeType,
    dateAdded = dateAdded,
    folderId = folderId,
    folderName = folderName,
    lastPlayedPosition = lastPlayedPosition,
    lastPlayedTime = lastPlayedTime,
    totalWatchTime = totalWatchTime,
    playCount = playCount,
    isFavorite = isFavorite,
    width = width,
    height = height
)
