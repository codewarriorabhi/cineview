package com.example.cineview.domain.repository

import com.example.cineview.domain.model.Bookmark
import kotlinx.coroutines.flow.Flow

interface BookmarkRepository {
    fun getBookmarksForVideo(videoId: Long): Flow<List<Bookmark>>
    suspend fun addBookmark(videoId: Long, timePosition: Long, label: String)
    suspend fun deleteBookmark(bookmark: Bookmark)
}
