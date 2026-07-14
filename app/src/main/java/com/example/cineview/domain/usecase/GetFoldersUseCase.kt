package com.example.cineview.domain.usecase

import com.example.cineview.domain.model.Folder
import com.example.cineview.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFoldersUseCase @Inject constructor(
    private val repository: FolderRepository
) {
    operator fun invoke(): Flow<List<Folder>> = repository.getFolders()
}
