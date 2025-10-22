package com.example.nearbycart.repository

import com.example.nearbycart.data.Store
import com.example.nearbycart.data.dao.StoreDao
import com.example.nearbycart.data.dao.UserDao
import com.example.nearbycart.network.NetworkModule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class PlacesRepository(
    private val storeDao: StoreDao,
    private val userDao: UserDao
) {
    private val apiService = NetworkModule.placesApiService

    suspend fun searchNearbyStores(
        lat: Double,
        lng: Double,
        radius: Int,
        query: String,
        apiKey: String
    ): Result<List<Store>> {
        return try {
            val location = "$lat,$lng"
            val response = apiService.getNearbyPlaces(
                location = location,
                radius = radius,
                keyword = query,
                apiKey = apiKey
            )

            if (response.status == "OK") {
                val stores = response.results.map { place ->
                    // Build photo URL from photo reference if available
                    val photoUrl = place.photos?.firstOrNull()?.let { photo ->
                        "https://maps.googleapis.com/maps/api/place/photo?maxwidth=400&photo_reference=${photo.photo_reference}&key=$apiKey"
                    }
                    
                    Store(
                        id = place.place_id,
                        name = place.name,
                        vicinity = place.vicinity,
                        lat = place.geometry.location.lat,
                        lng = place.geometry.location.lng,
                        rating = place.rating,
                        icon = place.icon,
                        photoUrl = photoUrl,
                        types = place.types,
                        priceLevel = place.price_level,
                        distance = calculateDistance(lat, lng, place.geometry.location.lat, place.geometry.location.lng),
                        searchQuery = query,
                        timestamp = System.currentTimeMillis()
                    )
                }
                storeDao.deleteStoresByQuery(query)
                storeDao.insertStores(stores)
                val locationStr = "${String.format("%.4f", lat)},${String.format("%.4f", lng)}"
                // Delete and reinsert to update timestamp for existing query
                userDao.deleteSearchByQuery(query)
                userDao.insertSearch(com.example.nearbycart.data.SearchHistory(
                    id = 0,
                    query = query,
                    timestamp = System.currentTimeMillis(),
                    location = locationStr
                ))
                userDao.keepOnlyRecentSearches()
                // Keep cached stores only for the most recent 3 search queries
                try {
                    val recent = userDao.getRecentSearches(3).first()
                    val recentQueries = recent.map { it.query }
                    if (recentQueries.isNotEmpty()) {
                        storeDao.deleteStoresNotInQueries(recentQueries)
                    }
                } catch (_: Exception) { }
                
                Result.success(stores)
            } else if (response.status == "ZERO_RESULTS") {
                // Online search returned no stores for the given radius
                Result.success(emptyList())
            } else {
                Result.failure(Exception("API Error: ${response.status}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchNearbyStoresWithOffline(
        lat: Double,
        lng: Double,
        radius: Int,
        query: String,
        apiKey: String
    ): Result<List<Store>> {
        return try {
            // Try online search first
            searchNearbyStores(lat, lng, radius, query, apiKey)
        } catch (e: Exception) {
            // If online fails, try to load from cache
            try {
                val cachedStores = storeDao.getStoresByQuery(query)
                var stores: List<Store>? = null
                cachedStores.collect { storeList ->
                    if (storeList.isNotEmpty()) {
                        stores = storeList
                    }
                }
                if (stores != null && stores!!.isNotEmpty()) {
                    Result.success(stores!!)
                } else {
                    Result.failure(Exception("No cached data available. Please connect to internet."))
                }
            } catch (cacheError: Exception) {
                Result.failure(Exception("Network error and no cached data available"))
            }
        }
    }

    fun getCachedStores(query: String): Flow<List<Store>> {
        return storeDao.getStoresByQuery(query)
    }

    fun getRecentSearches(): Flow<List<com.example.nearbycart.data.SearchHistory>> {
        return userDao.getRecentSearches(3)
    }
    
    suspend fun getCachedStoresForRecent(limit: Int = 3): List<Store> {
        val recent = try { userDao.getRecentSearches(limit).first() } catch (_: Exception) { emptyList() }
        if (recent.isEmpty()) return emptyList()
        val all = mutableListOf<Store>()
        for (h in recent) {
            try {
                val list = storeDao.getStoresByQuery(h.query).first()
                if (list.isNotEmpty()) all += list
            } catch (_: Exception) { }
        }
        return all
    }
    
    suspend fun getCachedStoresForQuery(query: String): List<Store>? {
        return try {
            val stores = storeDao.getStoresByQuery(query).first()
            if (stores.isNotEmpty()) {
                stores
            } else {
                null
            }
        } catch (e: Exception) {
            
            null
        }
    }
    
    suspend fun testApiConnection(apiKey: String): Boolean {
        return try {
            val response = apiService.getNearbyPlaces(
                location = "12.9352,77.6145", // Bengaluru coordinates
                radius = 1000,
                type = "store",
                keyword = "test",
                apiKey = apiKey
            )
            response.status == "OK" || response.status == "ZERO_RESULTS"
        } catch (e: Exception) {
            
            false
        }
    }

    private fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
                kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
                kotlin.math.sin(dLng / 2) * kotlin.math.sin(dLng / 2)
        val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return earthRadius * c / 1000.0
    }
}
