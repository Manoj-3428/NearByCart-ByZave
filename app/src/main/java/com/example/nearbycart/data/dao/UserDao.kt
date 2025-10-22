package com.example.nearbycart.data.dao

import androidx.room.*
import com.example.nearbycart.data.User
import com.example.nearbycart.data.SearchHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users LIMIT 1")
    fun getCurrentUser(): Flow<User?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)
    @Update
    suspend fun updateUser(user: User)
    @Query("UPDATE users SET name = :name, photoUrl = :photoUrl WHERE uid = :uid")
    suspend fun updateUserProfile(uid: String, name: String, photoUrl: String?)
    @Query("UPDATE users SET lastLocationLat = :lat, lastLocationLng = :lng, lastLocationName = :locationName WHERE uid = :uid")
    suspend fun updateUserLocation(uid: String, lat: Double, lng: Double, locationName: String?)
    @Query("DELETE FROM users")
    suspend fun deleteUser()
    @Query("SELECT * FROM search_history ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentSearches(limit: Int = 3): Flow<List<SearchHistory>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSearch(search: SearchHistory)
    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchByQuery(query: String)
    @Query("DELETE FROM search_history WHERE id NOT IN (SELECT id FROM search_history ORDER BY timestamp DESC LIMIT 3)")
    suspend fun keepOnlyRecentSearches()
    @Query("DELETE FROM search_history WHERE timestamp < :timestamp")
    suspend fun deleteOldSearches(timestamp: Long)
}
