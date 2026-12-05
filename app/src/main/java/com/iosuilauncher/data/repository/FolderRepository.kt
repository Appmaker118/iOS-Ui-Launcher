package com.iosuilauncher.data.repository

import com.iosuilauncher.data.dao.FolderDao
import com.iosuilauncher.data.model.FolderInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class FolderRepository @javax.inject.Inject constructor(
    private val folderDao: FolderDao
) {
    private val _folders = MutableStateFlow<List<FolderInfo>>(emptyList())
    val folders = _folders

    init {
        kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
            folderDao.getAllFolders().collect { _folders.value = it }
        }
    }

    suspend fun createFolder(name: String, pageIndex: Int, position: Int): FolderInfo {
        val folder = FolderInfo(FolderInfo.generateId(), name, pageIndex, position)
        folderDao.insert(folder)
        return folder
    }

    suspend fun deleteFolder(folderId: String) = folderDao.delete(folderId)
    suspend fun renameFolder(folderId: String, name: String) = folderDao.renameFolder(folderId, name)
    suspend fun moveFolder(folderId: String, position: Int, pageIndex: Int) = folderDao.moveFolder(folderId, position, pageIndex)

    fun getFoldersByPage(pageIndex: Int) = folderDao.getFoldersByPage(pageIndex)
    suspend fun getFolder(folderId: String) = folderDao.getFolder(folderId)
}