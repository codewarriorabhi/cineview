package com.example.cineview.domain.repository

import com.example.cineview.domain.model.Folder
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    fun getFolders(): Flow<List<Folder>>
    suspend fun refreshFolders()
}
