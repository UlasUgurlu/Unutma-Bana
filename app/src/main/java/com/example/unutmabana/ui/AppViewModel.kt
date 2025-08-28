package com.example.unutmabana.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppState(
    val isLoading: Boolean = true,
    val hasCurrentUser: Boolean = false
)

@HiltViewModel
class AppViewModel @Inject constructor() : ViewModel() {

    private val _appState = MutableStateFlow(AppState())
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    fun checkInitialState() {
        viewModelScope.launch {
            try {
                Log.d("AppViewModel", "Checking initial state (simplified)...")
                // Basit durumda her zaman false dön
                _appState.value = AppState(
                    isLoading = false,
                    hasCurrentUser = false
                )
                Log.d("AppViewModel", "App state updated: ${_appState.value}")
            } catch (e: Exception) {
                Log.e("AppViewModel", "Error checking initial state", e)
                _appState.value = AppState(
                    isLoading = false,
                    hasCurrentUser = false
                )
            }
        }
    }
}
