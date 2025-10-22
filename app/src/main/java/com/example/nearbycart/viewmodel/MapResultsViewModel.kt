package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.data.Store
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class MapResultsUiState(
    val stores: List<Store> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val animationPhase: Int = 0 // 0: India, 1: District, 2: Stores
)

class MapResultsViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(MapResultsUiState())
    val uiState: StateFlow<MapResultsUiState> = _uiState.asStateFlow()
    
    fun setStores(stores: List<Store>) {
        _uiState.value = _uiState.value.copy(stores = stores)
    }
    
    fun setAnimationPhase(phase: Int) {
        _uiState.value = _uiState.value.copy(animationPhase = phase)
    }
    
    fun setLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = loading)
    }
    
    fun setError(error: String?) {
        _uiState.value = _uiState.value.copy(error = error)
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}




