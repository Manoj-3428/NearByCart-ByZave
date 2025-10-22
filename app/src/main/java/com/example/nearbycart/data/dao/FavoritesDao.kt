package com.example.nearbycart.data.dao

import androidx.room.*
import com.example.nearbycart.data.Favorite
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<Favorite>>
    @Query("SELECT * FROM favorites WHERE storeId = :storeId LIMIT 1")
    suspend fun getFavoriteById(storeId: String): Favorite?
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE storeId = :storeId)")
    suspend fun isFavorite(storeId: String): Boolean
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: Favorite)
    @Delete
    suspend fun deleteFavorite(favorite: Favorite)
    @Query("DELETE FROM favorites WHERE storeId = :storeId")
    suspend fun deleteFavoriteById(storeId: String)
    @Query("DELETE FROM favorites")
    suspend fun deleteAllFavorites()
}
