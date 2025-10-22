package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.data.Store
import com.example.nearbycart.repository.PlacesRepository
import com.example.nearbycart.repository.RemoteConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class SearchViewModel(
    private val placesRepository: PlacesRepository,
    private val remoteConfigRepository: RemoteConfigRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    fun searchStores(
        query: String,
        lat: Double,
        lng: Double,
        apiKey: String
    ) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
                
                // Optionally load cached for fallback use only
                val cachedStores = placesRepository.getCachedStoresForQuery(query)
                
                val radius = remoteConfigRepository.getSearchRadius() * 1000
                
                // Test API connection first
                val apiWorking = placesRepository.testApiConnection(apiKey)
                if (!apiWorking) {
                    // Offline: show cached for current query, or fallback to last 3 cached searches
                    val fallback = if (cachedStores != null && cachedStores.isNotEmpty()) {
                        cachedStores
                    } else {
                        placesRepository.getCachedStoresForRecent(3)
                    }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        stores = fallback,
                        searchQuery = if (fallback.isNotEmpty()) query else "",
                        isOffline = true,
                        error = if (fallback.isNotEmpty()) "Showing cached results" else "No network and no cached data"
                    )
                    return@launch
                }
                
                placesRepository.searchNearbyStores(lat, lng, radius, query, apiKey)
                    .onSuccess { stores ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            stores = stores,
                            searchQuery = query,
                            isOffline = false,
                            error = null
                        )
                    }
                    .onFailure { error ->
                        // If online fails, show cached for query or last 3 cached
                        val fallback = if (cachedStores != null && cachedStores.isNotEmpty()) {
                            cachedStores
                        } else {
                            placesRepository.getCachedStoresForRecent(3)
                        }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            stores = fallback,
                            searchQuery = if (fallback.isNotEmpty()) query else "",
                            isOffline = true,
                            error = if (fallback.isNotEmpty()) "Showing cached results" else (error.message ?: "Network error occurred")
                        )
                    }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Unexpected error",
                    isOffline = true
                )
            }
        }
    }

    fun loadCachedStores(query: String) {
        viewModelScope.launch {
            try {
                val stores = placesRepository.getCachedStoresForQuery(query)
                if (stores != null && stores.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        stores = stores,
                        searchQuery = query,
                        isLoading = false,
                        isOffline = true,
                        error = "Using cached data"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        stores = emptyList(),
                        searchQuery = query,
                        isOffline = false,
                        error = "No cached data"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    stores = emptyList(),
                    searchQuery = query,
                    isOffline = false,
                    error = "Error loading cached data"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class SearchUiState(
    val isLoading: Boolean = false,
    val stores: List<Store> = emptyList(),
    val searchQuery: String = "",
    val error: String? = null,
    val isOffline: Boolean = false
)
