package com.example.nearbycart.data.dao

import androidx.room.*
import com.example.nearbycart.data.Store
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores WHERE searchQuery = :query ORDER BY distance ASC")
    fun getStoresByQuery(query: String): Flow<List<Store>>
    @Query("SELECT * FROM stores ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentStores(limit: Int = 10): Flow<List<Store>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<Store>)
    @Query("DELETE FROM stores WHERE searchQuery = :query")
    suspend fun deleteStoresByQuery(query: String)
    @Query("DELETE FROM stores WHERE timestamp < :timestamp")
    suspend fun deleteOldStores(timestamp: Long)
    @Query("DELETE FROM stores WHERE searchQuery NOT IN (:queries)")
    suspend fun deleteStoresNotInQueries(queries: List<String>)
}
