package com.example.cineview.data.repository

import com.example.cineview.data.local.db.BookmarkDao
import com.example.cineview.data.local.db.BookmarkEntity
import com.example.cineview.domain.model.Bookmark
import com.example.cineview.domain.repository.BookmarkRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookmarkRepositoryImpl @Inject constructor(
    private val bookmarkDao: BookmarkDao
) : BookmarkRepository {

    override fun getBookmarksForVideo(videoId: Long): Flow<List<Bookmark>> {
        return bookmarkDao.getBookmarksForVideo(videoId).map { entities ->
            entities.map { Bookmark(it.id, it.videoId, it.timePosition, it.label, it.createdAt) }
        }
    }

    override suspend fun addBookmark(videoId: Long, timePosition: Long, label: String) {
        bookmarkDao.insertBookmark(BookmarkEntity(videoId = videoId, timePosition = timePosition, label = label))
    }

    override suspend fun deleteBookmark(bookmark: Bookmark) {
        bookmarkDao.deleteBookmark(
            BookmarkEntity(bookmark.id, bookmark.videoId, bookmark.timePosition, bookmark.label, bookmark.createdAt)
        )
    }
}
