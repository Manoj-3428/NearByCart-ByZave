package com.example.nearbycart.network

import com.example.nearbycart.data.PlaceResult
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {
    @GET("place/nearbysearch/json")
    suspend fun getNearbyPlaces(
        @Query("location") location: String,
        @Query("radius") radius: Int,
        @Query("type") type: String = "store",
        @Query("keyword") keyword: String? = null,
        @Query("key") apiKey: String
    ): PlaceResult
}
