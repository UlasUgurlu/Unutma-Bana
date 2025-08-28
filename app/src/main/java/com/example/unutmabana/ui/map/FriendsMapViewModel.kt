package com.example.unutmabana.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.model.ConnectionStatus
import com.example.unutmabana.data.model.UserEntity
import com.example.unutmabana.domain.usecase.location.LocationUseCase
import com.example.unutmabana.domain.usecase.user.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendsMapUiState(
    val isLoading: Boolean = false,
    val friendsWithLocation: List<UserEntity> = emptyList(),
    val currentUser: UserEntity? = null,
    val isLocationSharingEnabled: Boolean = false,
    val focusedFriendId: String? = null,
    val error: String? = null
)

@HiltViewModel
class FriendsMapViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getUsersWithVisibleLocationsUseCase: GetUsersWithVisibleLocationsUseCase,
    private val updateUserLocationUseCase: UpdateUserLocationUseCase,
    private val updateConnectionStatusUseCase: UpdateConnectionStatusUseCase,
    private val locationUseCase: LocationUseCase,
    private val userRepository: com.example.unutmabana.data.repository.UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsMapUiState())
    val uiState: StateFlow<FriendsMapUiState> = _uiState.asStateFlow()

    fun loadFriendsWithLocations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                getCurrentUserUseCase().collect { currentUser ->
                    if (currentUser != null) {
                        _uiState.value = _uiState.value.copy(
                            currentUser = currentUser,
                            isLocationSharingEnabled = currentUser.lastKnownLatitude != null
                        )
                        
                        // Load friends with visible locations
                        getUsersWithVisibleLocationsUseCase(currentUser.id).collect { friends ->
                            _uiState.value = _uiState.value.copy(
                                friendsWithLocation = friends,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Konumlar yüklenemedi"
                )
            }
        }
    }

    fun refreshLocations() {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                // Update current user's location if sharing is enabled
                if (_uiState.value.isLocationSharingEnabled) {
                    try {
                        val location = locationUseCase.getCurrentLocation()
                        location?.let {
                            updateUserLocationUseCase(currentUser.id, it.latitude, it.longitude)
                        }
                    } catch (e: SecurityException) {
                        _uiState.value = _uiState.value.copy(
                            error = "Konum izni gereklidir"
                        )
                        return@launch
                    } catch (e: IllegalStateException) {
                        _uiState.value = _uiState.value.copy(
                            error = "Konum servisleri kapalı"
                        )
                        return@launch
                    }
                }
                
                // Refresh the data
                loadFriendsWithLocations()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Konumlar güncellenemedi"
                )
            }
        }
    }

    fun toggleMyLocationSharing() {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                val isCurrentlyEnabled = _uiState.value.isLocationSharingEnabled
                
                if (!isCurrentlyEnabled) {
                    // Enable location sharing - get real location
                    try {
                        val location = locationUseCase.getCurrentLocation()
                        if (location != null) {
                            updateUserLocationUseCase(currentUser.id, location.latitude, location.longitude)
                            updateConnectionStatusUseCase(currentUser.id, ConnectionStatus.ONLINE)
                            
                            // Start location updates
                            startLocationUpdates()
                        } else {
                            _uiState.value = _uiState.value.copy(
                                error = "Konum alınamadı"
                            )
                            return@launch
                        }
                    } catch (e: SecurityException) {
                        _uiState.value = _uiState.value.copy(
                            error = "Konum izni gereklidir"
                        )
                        return@launch
                    } catch (e: IllegalStateException) {
                        _uiState.value = _uiState.value.copy(
                            error = "Konum servisleri kapalı"
                        )
                        return@launch
                    }
                } else {
                    // Disable location sharing - clear location
                    val updatedUser = currentUser.copy(
                        lastKnownLatitude = null,
                        lastKnownLongitude = null,
                        lastLocationUpdate = null,
                        connectionStatus = ConnectionStatus.OFFLINE
                    )
                    userRepository.updateUser(updatedUser)
                }
                
                _uiState.value = _uiState.value.copy(
                    isLocationSharingEnabled = !isCurrentlyEnabled
                )
                
                // Refresh data
                loadFriendsWithLocations()
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Konum paylaşımı değiştirilemedi"
                )
            }
        }
    }

    fun focusOnFriend(friendId: String) {
        _uiState.value = _uiState.value.copy(focusedFriendId = friendId)
        
        // In a real app, this would animate the map to focus on the friend's location
        // For now, we'll just highlight the friend temporarily
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000) // Keep focus for 2 seconds
            _uiState.value = _uiState.value.copy(focusedFriendId = null)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun updateLocationPermissions() {
        viewModelScope.launch {
            try {
                // In a real app, this would request location permissions
                // and start location updates if granted
                
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                // Mock enabling location sharing after permission is granted
                val mockLatitude = 41.0082 + (Math.random() - 0.5) * 0.01
                val mockLongitude = 28.9784 + (Math.random() - 0.5) * 0.01
                
                updateUserLocationUseCase(currentUser.id, mockLatitude, mockLongitude)
                updateConnectionStatusUseCase(currentUser.id, ConnectionStatus.ONLINE)
                
                _uiState.value = _uiState.value.copy(isLocationSharingEnabled = true)
                
                loadFriendsWithLocations()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Konum izinleri alınamadı"
                )
            }
        }
    }

    fun startLocationUpdates() {
        viewModelScope.launch {
            // Start real location updates
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                if (_uiState.value.isLocationSharingEnabled) {
                    locationUseCase.getLocationUpdates().collect { location ->
                        updateUserLocationUseCase(currentUser.id, location.latitude, location.longitude)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Konum güncellemeleri başlatılamadı"
                )
            }
        }
    }
}
