package com.example.cineview.data.repository

import com.example.cineview.data.local.db.VideoDao
import com.example.cineview.domain.model.Folder
import com.example.cineview.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepositoryImpl @Inject constructor(
    private val videoDao: VideoDao
) : FolderRepository {

    override fun getFolders(): Flow<List<Folder>> {
        return videoDao.getDistinctFolders().map { summaries ->
            summaries.map { summary ->
                val folderPath = File(summary.path).parent ?: ""
                Folder(
                    id = summary.folderId,
                    name = summary.folderName,
                    path = folderPath
                    // videoCount can be calculated if needed, or added to query
                )
            }
        }
    }

    override suspend fun refreshFolders() {
        // Handled by VideoRepository.refreshVideos() since folders are derived from videos
    }
}
