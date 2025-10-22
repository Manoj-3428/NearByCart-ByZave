package com.example.nearbycart.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_items")
data class SavedItem(
    @PrimaryKey val storeId: String,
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
    val savedAt: Long = System.currentTimeMillis(),
    val syncedToFirestore: Boolean = false
)
