package com.example.nearbycart.data.dao

import androidx.room.*
import com.example.nearbycart.data.SavedItem
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedItemsDao {
    @Query("SELECT * FROM saved_items ORDER BY savedAt DESC")
    fun getAllSavedItems(): Flow<List<SavedItem>>
    @Query("SELECT * FROM saved_items WHERE storeId = :storeId LIMIT 1")
    suspend fun getSavedItemById(storeId: String): SavedItem?
    @Query("SELECT EXISTS(SELECT 1 FROM saved_items WHERE storeId = :storeId)")
    suspend fun isSaved(storeId: String): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedItem(savedItem: SavedItem)
    @Delete
    suspend fun deleteSavedItem(savedItem: SavedItem)
    @Query("DELETE FROM saved_items WHERE storeId = :storeId")
    suspend fun deleteSavedItemById(storeId: String)
    @Query("DELETE FROM saved_items")
    suspend fun deleteAllSavedItems()
    @Query("SELECT * FROM saved_items WHERE syncedToFirestore = 0")
    suspend fun getUnsyncedItems(): List<SavedItem>
    @Query("UPDATE saved_items SET syncedToFirestore = 1 WHERE storeId = :storeId")
    suspend fun markAsSynced(storeId: String)
}
