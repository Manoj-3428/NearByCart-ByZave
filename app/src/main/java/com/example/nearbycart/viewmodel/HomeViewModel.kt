package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.data.SearchHistory
import com.example.nearbycart.data.Store
import com.example.nearbycart.repository.PlacesRepository
import com.example.nearbycart.repository.RemoteConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val placesRepository: PlacesRepository,
    private val remoteConfigRepository: RemoteConfigRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadRemoteConfig()
        loadRecentSearches()
    }

    private fun loadRemoteConfig() {
        viewModelScope.launch {
            println("HomeViewModel: Starting loadRemoteConfig...")
            remoteConfigRepository.fetchAndActivate()
                .onSuccess { config ->
                    println("HomeViewModel: Remote Config fetch successful")
                    println("HomeViewModel: Banner Message: '${config.bannerMessage}'")
                    println("HomeViewModel: Featured Category: '${config.featuredCategory}'")
                    _uiState.value = _uiState.value.copy(
                        bannerMessage = config.bannerMessage,
                        featuredCategory = config.featuredCategory
                    )
                }
                .onFailure { error ->
                    println("HomeViewModel: Remote Config fetch failed: ${error.message}")
                    val config = remoteConfigRepository.getRemoteConfigData()
                    println("HomeViewModel: Using cached config - Banner: '${config.bannerMessage}'")
                    _uiState.value = _uiState.value.copy(
                        bannerMessage = config.bannerMessage,
                        featuredCategory = config.featuredCategory
                    )
                }
        }
    }

    private fun loadRecentSearches() {
        viewModelScope.launch {
            try {
                placesRepository.getRecentSearches().collect { searches ->
                    _uiState.value = _uiState.value.copy(recentSearches = searches.take(3))
                }
            } catch (e: Exception) {
                // Handle error silently
                _uiState.value = _uiState.value.copy(recentSearches = emptyList())
            }
        }
    }

    fun onSearchClick(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearSearch() {
        _uiState.value = _uiState.value.copy(searchQuery = "")
    }
    
    suspend fun getCachedStoresForRecentSearch(query: String): List<Store>? {
        println("HomeViewModel: getCachedStoresForRecentSearch called with query: $query")
        val result = placesRepository.getCachedStoresForQuery(query)
        println("HomeViewModel: getCachedStoresForRecentSearch returning: ${result?.size ?: 0} stores")
        return result
    }
    
    fun forceRefreshRemoteConfig() {
        viewModelScope.launch {
            println("HomeViewModel: Force refreshing Remote Config...")
            remoteConfigRepository.forceRefresh()
                .onSuccess { config ->
                    println("HomeViewModel: Force refresh successful")
                    println("HomeViewModel: Banner Message: '${config.bannerMessage}'")
                    _uiState.value = _uiState.value.copy(
                        bannerMessage = config.bannerMessage,
                        featuredCategory = config.featuredCategory
                    )
                }
                .onFailure { error ->
                    println("HomeViewModel: Force refresh failed: ${error.message}")
                }
        }
    }
}

data class HomeUiState(
    val searchQuery: String = "",
    val bannerMessage: String = "",
    val featuredCategory: String = "",
    val recentSearches: List<SearchHistory> = emptyList()
)
