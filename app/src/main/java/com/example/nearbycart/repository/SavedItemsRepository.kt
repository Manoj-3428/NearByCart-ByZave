package com.example.nearbycart.repository

import com.example.nearbycart.data.SavedItem
import com.example.nearbycart.data.Store
import com.example.nearbycart.data.dao.SavedItemsDao
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await


class SavedItemsRepository(
    private val savedItemsDao: SavedItemsDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val collectionName = "nearbyCartItems"

    fun getAllSavedItems(): Flow<List<SavedItem>> = savedItemsDao.getAllSavedItems()
    
    suspend fun isSaved(storeId: String): Boolean = savedItemsDao.isSaved(storeId)
    
    suspend fun saveItem(store: Store): Result<Unit> {
        return try {
            val savedItem = SavedItem(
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
                distance = store.distance,
                syncedToFirestore = false
            )
            savedItemsDao.insertSavedItem(savedItem)
            
            // Sync to Firestore in background
            syncToFirestore(savedItem)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun removeSavedItem(storeId: String): Result<Unit> {
        return try {
            savedItemsDao.deleteSavedItemById(storeId)
            
            // Remove from Firestore in background
            removeFromFirestore(storeId)
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun toggleSavedItem(store: Store): Result<Boolean> {
        return try {
            val isCurrentlySaved = savedItemsDao.isSaved(store.id)
            if (isCurrentlySaved) {
                removeSavedItem(store.id)
                Result.success(false)
            } else {
                saveItem(store)
                Result.success(true)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun syncToFirestore(savedItem: SavedItem) {
        try {
            val data = mapOf(
                "storeId" to savedItem.storeId,
                "name" to savedItem.name,
                "vicinity" to savedItem.vicinity,
                "lat" to savedItem.lat,
                "lng" to savedItem.lng,
                "rating" to savedItem.rating,
                "icon" to savedItem.icon,
                "photoUrl" to savedItem.photoUrl,
                "types" to savedItem.types,
                "priceLevel" to savedItem.priceLevel,
                "distance" to savedItem.distance,
                "savedAt" to savedItem.savedAt
            )
            
            firestore.collection(collectionName)
                .document(savedItem.storeId)
                .set(data)
                .await()
            
            // Mark as synced
            savedItemsDao.markAsSynced(savedItem.storeId)
        } catch (e: Exception) {
            // Firestore sync failed, but local save succeeded
            // Will retry on next app launch
        }
    }
    
    private suspend fun removeFromFirestore(storeId: String) {
        try {
            firestore.collection(collectionName)
                .document(storeId)
                .delete()
                .await()
        } catch (e: Exception) {
            // Firestore removal failed, but local removal succeeded
        }
    }
    
    suspend fun syncUnsyncedItems() {
        try {
            val unsyncedItems = savedItemsDao.getUnsyncedItems()
            for (item in unsyncedItems) {
                syncToFirestore(item)
            }
        } catch (e: Exception) {
            // Sync failed, will retry later
        }
    }
}
