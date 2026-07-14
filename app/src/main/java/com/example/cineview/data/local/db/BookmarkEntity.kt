package com.example.cineview.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: Long,
    val timePosition: Long,
    val label: String,
    val createdAt: Long = System.currentTimeMillis()
)
