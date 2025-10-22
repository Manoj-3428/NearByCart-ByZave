package com.example.nearbycart.manager

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nearbycart.data.User
import com.example.nearbycart.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SessionManager(
    private val authRepository: AuthRepository,
    private val context: Context
) : ViewModel() {
    private val prefs: SharedPreferences = context.getSharedPreferences("session_prefs", Context.MODE_PRIVATE)
    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()
    init {
        checkExistingSession()
    }
    private fun checkExistingSession() {
        viewModelScope.launch {
            try {
                if (authRepository.isUserSignedIn()) {
                    authRepository.getCurrentUser().collect { user ->
                        if (user != null) {
                            _sessionState.value = _sessionState.value.copy(
                                isLoggedIn = true,
                                user = user,
                                isLoading = false
                            )
                        } else {
                            signOut()
                        }
                    }
                } else {
                    _sessionState.value = _sessionState.value.copy(
                        isLoggedIn = false,
                        user = null,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _sessionState.value = _sessionState.value.copy(
                    isLoggedIn = false,
                    user = null,
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
    fun signOut() {
        viewModelScope.launch {
            try {
                authRepository.signOut()
                clearSessionData()
                _sessionState.value = SessionState(
                    isLoggedIn = false,
                    user = null,
                    isLoading = false
                )
            } catch (e: Exception) {
                _sessionState.value = _sessionState.value.copy(
                    error = e.message
                )
            }
        }
    }
    private fun saveSessionData(user: User) {
        prefs.edit().apply {
            putString("user_id", user.uid)
            putString("user_email", user.email)
            putString("user_name", user.name)
            putString("user_photo", user.photoUrl ?: "")
            putLong("last_login", user.lastLogin)
            putBoolean("is_logged_in", true)
            apply()
        }
    }
    private fun clearSessionData() {
        prefs.edit().apply {
            remove("user_id")
            remove("user_email")
            remove("user_name")
            remove("user_photo")
            remove("last_login")
            putBoolean("is_logged_in", false)
            apply()
        }
    }

}

data class SessionState(
    val isLoggedIn: Boolean = false,
    val user: User? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)
