package com.iosuilauncher.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iosuilauncher.data.model.FolderInfo
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(folder: FolderInfo)

    @Update
    suspend fun update(folder: FolderInfo)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM folders ORDER BY pageIndex ASC, position ASC")
    fun getAllFolders(): Flow<List<FolderInfo>>

    @Query("SELECT * FROM folders WHERE pageIndex = :pageIndex ORDER BY position ASC")
    fun getFoldersByPage(pageIndex: Int): Flow<List<FolderInfo>>

    @Query("SELECT * FROM folders WHERE id = :id")
    suspend fun getFolder(id: String): FolderInfo?

    @Query("UPDATE folders SET name = :name WHERE id = :id")
    suspend fun renameFolder(id: String, name: String)

    @Query("UPDATE folders SET position = :position, pageIndex = :pageIndex WHERE id = :id")
    suspend fun moveFolder(id: String, position: Int, pageIndex: Int)
}