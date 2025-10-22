package com.example.nearbycart.data

data class RemoteConfigData(
    val defaultRadiusKm: Int,
    val featuredCategory: String,
    val bannerMessage: String
)
data class AppSettings(
    val searchRadius: Int,
    val useLocationAuto: Boolean,
    val lastLocation: LocationData?
)
data class LocationData(
    val lat: Double,
    val lng: Double,
    val address: String?
)
