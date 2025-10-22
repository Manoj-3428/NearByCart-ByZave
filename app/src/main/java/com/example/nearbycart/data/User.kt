package com.example.nearbycart.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,
    val email: String,
    val name: String,
    val photoUrl: String?,
    val lastLogin: Long,
    val lastLocationLat: Double?,
    val lastLocationLng: Double?,
    val lastLocationName: String?
)

@Entity(tableName = "search_history", indices = [androidx.room.Index(value = ["query"], unique = true)])
data class SearchHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val query: String,
    val timestamp: Long,
    val location: String?
)
