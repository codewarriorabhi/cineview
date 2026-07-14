package com.example.cineview.domain.model

import android.net.Uri

data class Video(
    val id: Long,
    val title: String,
    val uri: Uri,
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
) {
    val isCompleted: Boolean
        get() = duration > 0 && lastPlayedPosition >= (duration * 0.95) // 95% watched considered completed
}
