package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.data.Favorite
import com.example.nearbycart.data.Store
import com.example.nearbycart.repository.FavoritesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val favorites: List<Favorite> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class FavoritesViewModel(
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    private val _favoriteStatuses = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val favoriteStatuses: StateFlow<Map<String, Boolean>> = _favoriteStatuses.asStateFlow()

    init {
        loadFavorites()
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                favoritesRepository.getAllFavorites().collect { favorites ->
                    _uiState.value = _uiState.value.copy(
                        favorites = favorites,
                        isLoading = false
                    )
                    // Update favorite statuses
                    val statusMap = favorites.associate { it.storeId to true }
                    _favoriteStatuses.value = statusMap
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load favorites"
                )
            }
        }
    }

    fun isFavorite(storeId: String): Boolean {
        return _favoriteStatuses.value[storeId] ?: false
    }

    fun toggleFavorite(store: Store) {
        viewModelScope.launch {
            try {
                val result = favoritesRepository.toggleFavorite(store)
                if (result.isSuccess) {
                    val isNowFavorite = result.getOrNull() ?: false
                    val currentStatuses = _favoriteStatuses.value.toMutableMap()
                    if (isNowFavorite) {
                        currentStatuses[store.id] = true
                    } else {
                        currentStatuses.remove(store.id)
                    }
                    _favoriteStatuses.value = currentStatuses
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = result.exceptionOrNull()?.message ?: "Failed to toggle favorite"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to toggle favorite"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
