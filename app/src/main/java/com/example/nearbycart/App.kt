package com.example.nearbycart

import android.app.Application
import com.example.nearbycart.data.database.AppDatabase

class App : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
}
