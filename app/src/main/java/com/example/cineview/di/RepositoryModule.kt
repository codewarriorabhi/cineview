package com.example.cineview.di

import com.example.cineview.data.repository.BookmarkRepositoryImpl
import com.example.cineview.data.repository.FolderRepositoryImpl
import com.example.cineview.data.repository.PlaylistRepositoryImpl
import com.example.cineview.data.repository.VideoRepositoryImpl
import com.example.cineview.domain.repository.BookmarkRepository
import com.example.cineview.domain.repository.FolderRepository
import com.example.cineview.domain.repository.PlaylistRepository
import com.example.cineview.domain.repository.VideoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindVideoRepository(
        videoRepositoryImpl: VideoRepositoryImpl
    ): VideoRepository

    @Binds
    @Singleton
    abstract fun bindFolderRepository(
        folderRepositoryImpl: FolderRepositoryImpl
    ): FolderRepository

    @Binds
    @Singleton
    abstract fun bindPlaylistRepository(
        playlistRepositoryImpl: PlaylistRepositoryImpl
    ): PlaylistRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(
        bookmarkRepositoryImpl: BookmarkRepositoryImpl
    ): BookmarkRepository
}
