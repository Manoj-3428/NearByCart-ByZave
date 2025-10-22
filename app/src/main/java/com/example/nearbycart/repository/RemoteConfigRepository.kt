package com.example.nearbycart.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.nearbycart.data.RemoteConfigData
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.tasks.await

class RemoteConfigRepository(
    private val context: Context
) {
    private val remoteConfig: FirebaseRemoteConfig = Firebase.remoteConfig
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    init {
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 0 // Allow immediate fetch for testing
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
        
        remoteConfig.setDefaultsAsync(mapOf(
            "search_radius" to 3,
            "featured_category" to "electronics",
            "banner_message" to "Explore deals near you!"
        ))
    }

    suspend fun fetchAndActivate(): Result<RemoteConfigData> {
        return try {
            
            // First, try to fetch fresh data from server
            val fetchResult = remoteConfig.fetch().await()
            
            // Then activate the fetched data
            val activateResult = remoteConfig.activate().await()
            
            if (!activateResult) {
            }
            
            // Get all keys to see what's available
            val allKeys = remoteConfig.all.keys
            
            // Get the values after activation
            val bannerMessage = remoteConfig.getString("banner_message")
            val featuredCategory = remoteConfig.getString("featured_category")
            val searchRadius = remoteConfig.getLong("search_radius").toInt()
            
            
            
            // Check if we got the expected values
            if (bannerMessage == "Explore deals near you!") {
            }
            
            val data = RemoteConfigData(
                defaultRadiusKm = searchRadius,
                featuredCategory = featuredCategory,
                bannerMessage = bannerMessage
            )
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getRemoteConfigData(): RemoteConfigData {
        return RemoteConfigData(
            defaultRadiusKm = remoteConfig.getLong("search_radius").toInt(),
            featuredCategory = remoteConfig.getString("featured_category"),
            bannerMessage = remoteConfig.getString("banner_message")
        )
    }

    fun getSearchRadius(): Int {
        return prefs.getInt("search_radius", remoteConfig.getLong("search_radius").toInt())
    }

    fun setSearchRadius(radius: Int) {
        prefs.edit().putInt("search_radius", radius).apply()
    }

    fun getUseLocationAuto(): Boolean {
        return prefs.getBoolean("use_location_auto", true)
    }

    fun setUseLocationAuto(use: Boolean) {
        prefs.edit().putBoolean("use_location_auto", use).apply()
    }
    
    suspend fun forceRefresh(): Result<RemoteConfigData> {
        return try {
            
            // Clear any cached data and fetch fresh
            remoteConfig.fetch().await()
            val activateResult = remoteConfig.activate().await()
            
            
            
            if (!activateResult) {
            }
            
            // Get all available keys
            val allKeys = remoteConfig.all.keys
            
            val bannerMessage = remoteConfig.getString("banner_message")
            val featuredCategory = remoteConfig.getString("featured_category")
            val searchRadius = remoteConfig.getLong("search_radius").toInt()
            
            
            
            if (bannerMessage == "Explore deals near you!") {
            }
            
            val data = RemoteConfigData(
                defaultRadiusKm = searchRadius,
                featuredCategory = featuredCategory,
                bannerMessage = bannerMessage
            )
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
