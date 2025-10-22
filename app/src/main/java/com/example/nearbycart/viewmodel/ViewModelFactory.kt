package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nearbycart.App
import com.example.nearbycart.repository.AuthRepository
import com.example.nearbycart.repository.FavoritesRepository
import com.example.nearbycart.repository.PlacesRepository
import com.example.nearbycart.repository.RemoteConfigRepository
import com.example.nearbycart.repository.SavedItemsRepository

class ViewModelFactory(private val app: App) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                val authRepository = AuthRepository(
                    app.database.userDao()
                )
                AuthViewModel(authRepository) as T
            }
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> {
                val placesRepository = PlacesRepository(
                    app.database.storeDao(),
                    app.database.userDao()
                )
                val remoteConfigRepository = RemoteConfigRepository(app.applicationContext)
                HomeViewModel(placesRepository, remoteConfigRepository) as T
            }
            modelClass.isAssignableFrom(SearchViewModel::class.java) -> {
                val placesRepository = PlacesRepository(
                    app.database.storeDao(),
                    app.database.userDao()
                )
                val remoteConfigRepository = RemoteConfigRepository(app.applicationContext)
                SearchViewModel(placesRepository, remoteConfigRepository) as T
            }
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> {
                val remoteConfigRepository = RemoteConfigRepository(app.applicationContext)
                SettingsViewModel(remoteConfigRepository) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                val authRepository = AuthRepository(
                    app.database.userDao()
                )
                ProfileViewModel(authRepository, app.applicationContext) as T
            }
            modelClass.isAssignableFrom(FavoritesViewModel::class.java) -> {
                val favoritesRepository = FavoritesRepository(
                    app.database.favoritesDao()
                )
                FavoritesViewModel(favoritesRepository) as T
            }
            modelClass.isAssignableFrom(SavedItemsViewModel::class.java) -> {
                val savedItemsRepository = SavedItemsRepository(
                    app.database.savedItemsDao()
                )
                SavedItemsViewModel(savedItemsRepository) as T
            }
            modelClass.isAssignableFrom(MapResultsViewModel::class.java) -> {
                MapResultsViewModel() as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
