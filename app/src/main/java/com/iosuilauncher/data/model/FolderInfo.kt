package com.iosuilauncher.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "folders")
data class FolderInfo(
    @PrimaryKey
    val id: String,
    val name: String,
    val pageIndex: Int = 0,
    val position: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        fun generateId(): String = "folder_${System.currentTimeMillis()}_${(Math.random() * 10000).toInt()}"
    }
}