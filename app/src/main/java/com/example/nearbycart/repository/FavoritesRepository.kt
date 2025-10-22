package com.example.nearbycart.repository

import com.example.nearbycart.data.Favorite
import com.example.nearbycart.data.Store
import com.example.nearbycart.data.dao.FavoritesDao
import kotlinx.coroutines.flow.Flow

class FavoritesRepository(
    private val favoritesDao: FavoritesDao
) {
    fun getAllFavorites(): Flow<List<Favorite>> = favoritesDao.getAllFavorites()
    
    suspend fun isFavorite(storeId: String): Boolean = favoritesDao.isFavorite(storeId)
    
    suspend fun addToFavorites(store: Store): Result<Unit> {
        return try {
            val favorite = Favorite(
                storeId = store.id,
                name = store.name,
                vicinity = store.vicinity,
                lat = store.lat,
                lng = store.lng,
                rating = store.rating,
                icon = store.icon,
                photoUrl = store.photoUrl,
                types = store.types,
                priceLevel = store.priceLevel,
                distance = store.distance
            )
            favoritesDao.insertFavorite(favorite)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun toggleFavorite(store: Store): Result<Boolean> {
        return try {
            val isCurrentlyFavorite = favoritesDao.isFavorite(store.id)
            if (isCurrentlyFavorite) {
                favoritesDao.deleteFavoriteById(store.id)
                Result.success(false)
            } else {
                addToFavorites(store)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
