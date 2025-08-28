package com.example.unutmabana.ui.screens.location

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class LocationPickerUiState(
    val selectedLocation: Pair<Double, Double>? = null,
    val selectedLocationName: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class LocationPickerViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(LocationPickerUiState())
    val uiState: StateFlow<LocationPickerUiState> = _uiState.asStateFlow()
    
    @SuppressLint("MissingPermission")
    fun getCurrentLocation(context: Context) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                val location = fusedLocationClient.lastLocation.await()
                
                if (location != null) {
                    _uiState.value = _uiState.value.copy(
                        selectedLocation = Pair(location.latitude, location.longitude),
                        selectedLocationName = "Mevcut Konum",
                        isLoading = false
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Konum alınamadı"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Konum alınamadı: ${e.message}"
                )
            }
        }
    }
    
    fun selectLocation(latitude: Double, longitude: Double, name: String) {
        _uiState.value = _uiState.value.copy(
            selectedLocation = Pair(latitude, longitude),
            selectedLocationName = name
        )
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
