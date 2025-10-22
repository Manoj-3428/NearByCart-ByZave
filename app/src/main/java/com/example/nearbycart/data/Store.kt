package com.example.nearbycart.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stores")
data class Store(
    @PrimaryKey val id: String,
    val name: String,
    val vicinity: String,
    val lat: Double,
    val lng: Double,
    val rating: Double?,
    val icon: String?,
    val photoUrl: String?,
    val types: List<String> = emptyList(),
    val priceLevel: Int?,
    val distance: Double?,
    val searchQuery: String,
    val timestamp: Long
)

data class PlaceResult(
    val results: List<Place>,
    val status: String
)

data class Place(
    val place_id: String,
    val name: String,
    val vicinity: String,
    val geometry: Geometry,
    val rating: Double?,
    val icon: String?,
    val types: List<String>,
    val price_level: Int?,
    val photos: List<Photo>?
)

data class Photo(
    val photo_reference: String,
    val height: Int,
    val width: Int
)

data class Geometry(
    val location: Location
)

data class Location(
    val lat: Double,
    val lng: Double
)
