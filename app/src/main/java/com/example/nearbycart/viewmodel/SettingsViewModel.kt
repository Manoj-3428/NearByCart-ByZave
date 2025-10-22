package com.example.nearbycart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.repository.RemoteConfigRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val remoteConfigRepository: RemoteConfigRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val config = remoteConfigRepository.getRemoteConfigData()
            val searchRadius = remoteConfigRepository.getSearchRadius().toFloat()
            val useLocationAuto = remoteConfigRepository.getUseLocationAuto()
            
            _uiState.value = _uiState.value.copy(
                searchRadius = searchRadius,
                useLocationAuto = useLocationAuto,
                defaultRadius = config.defaultRadiusKm,
                featuredCategory = config.featuredCategory,
                bannerMessage = config.bannerMessage
            )
        }
    }

    fun setSearchRadius(radius: Float) {
        remoteConfigRepository.setSearchRadius(radius.toInt())
        _uiState.value = _uiState.value.copy(searchRadius = radius)
    }

    fun setUseLocationAuto(use: Boolean) {
        remoteConfigRepository.setUseLocationAuto(use)
        _uiState.value = _uiState.value.copy(useLocationAuto = use)
    }
}

data class SettingsUiState(
    val searchRadius: Float = 3f,
    val useLocationAuto: Boolean = true,
    val defaultRadius: Int = 3,
    val featuredCategory: String = "",
    val bannerMessage: String = ""
)
