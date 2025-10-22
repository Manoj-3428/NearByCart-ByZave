package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.data.SavedItem
import com.example.nearbycart.data.Store
import com.example.nearbycart.repository.SavedItemsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SavedItemsUiState(
    val savedItems: List<SavedItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class SavedItemsViewModel(
    private val savedItemsRepository: SavedItemsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedItemsUiState())
    val uiState: StateFlow<SavedItemsUiState> = _uiState.asStateFlow()

    private val _savedStatuses = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val savedStatuses: StateFlow<Map<String, Boolean>> = _savedStatuses.asStateFlow()

    init {
        loadSavedItems()
    }

    private fun loadSavedItems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                savedItemsRepository.getAllSavedItems().collect { savedItems ->
                    _uiState.value = _uiState.value.copy(
                        savedItems = savedItems,
                        isLoading = false
                    )
                    // Update saved statuses
                    val statusMap = savedItems.associate { it.storeId to true }
                    _savedStatuses.value = statusMap
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load saved items"
                )
            }
        }
    }

    fun isSaved(storeId: String): Boolean {
        return _savedStatuses.value[storeId] ?: false
    }

    fun toggleSavedItem(store: Store) {
        viewModelScope.launch {
            try {
                val result = savedItemsRepository.toggleSavedItem(store)
                if (result.isSuccess) {
                    val isNowSaved = result.getOrNull() ?: false
                    val currentStatuses = _savedStatuses.value.toMutableMap()
                    if (isNowSaved) {
                        currentStatuses[store.id] = true
                    } else {
                        currentStatuses.remove(store.id)
                    }
                    _savedStatuses.value = currentStatuses
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = result.exceptionOrNull()?.message ?: "Failed to toggle saved item"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to toggle saved item"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
