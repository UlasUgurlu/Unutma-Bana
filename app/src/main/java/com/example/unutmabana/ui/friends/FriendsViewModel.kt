package com.example.unutmabana.ui.friends

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.model.*
import com.example.unutmabana.domain.usecase.user.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FriendsUiState(
    val isLoading: Boolean = false,
    val friends: List<UserEntity> = emptyList(),
    val friendsWithLocation: List<UserEntity> = emptyList(),
    val sharedReminders: List<SharedReminderEntity> = emptyList(),
    val pendingRequests: List<UserConnectionEntity> = emptyList(),
    val currentUser: UserEntity? = null,
    val error: String? = null
)

@HiltViewModel
class FriendsViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getUsersWithVisibleLocationsUseCase: GetUsersWithVisibleLocationsUseCase,
    private val getSharedRemindersUseCase: GetSharedRemindersUseCase,
    private val sendConnectionRequestUseCase: SendConnectionRequestUseCase,
    private val acceptConnectionRequestUseCase: AcceptConnectionRequestUseCase,
    private val shareReminderUseCase: ShareReminderUseCase,
    private val userRepository: com.example.unutmabana.data.repository.UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FriendsUiState())
    val uiState: StateFlow<FriendsUiState> = _uiState.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                getCurrentUserUseCase().collect { currentUser ->
                    if (currentUser != null) {
                        _uiState.value = _uiState.value.copy(currentUser = currentUser)
                        
                        // Load friends with connections
                        userRepository.getUsersWithConnections(currentUser.id).collect { friends ->
                            _uiState.value = _uiState.value.copy(friends = friends)
                        }
                        
                        // Load friends with visible locations
                        getUsersWithVisibleLocationsUseCase(currentUser.id).collect { friendsWithLocation ->
                            _uiState.value = _uiState.value.copy(friendsWithLocation = friendsWithLocation)
                        }
                        
                        // Load shared reminders
                        getSharedRemindersUseCase(currentUser.id).collect { sharedReminders ->
                            _uiState.value = _uiState.value.copy(sharedReminders = sharedReminders)
                        }
                        
                        // Load pending requests
                        userRepository.getPendingConnectionRequests(currentUser.id).collect { pendingRequests ->
                            _uiState.value = _uiState.value.copy(
                                pendingRequests = pendingRequests,
                                isLoading = false
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Bir hata oluştu"
                )
            }
        }
    }

    fun sendFriendRequest(email: String, message: String) {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                // Search for user by email in the real database
                val existingUsers = userRepository.getAllOtherUsers().first()
                val targetUser = existingUsers.find { it.email.equals(email, ignoreCase = true) }
                
                if (targetUser == null) {
                    _uiState.value = _uiState.value.copy(
                        error = "Bu e-posta adresiyle kayıtlı kullanıcı bulunamadı"
                    )
                    return@launch
                }
                
                // Check if already connected
                val isAlreadyConnected = userRepository.isUserConnectedTo(currentUser.id, targetUser.id)
                if (isAlreadyConnected) {
                    _uiState.value = _uiState.value.copy(
                        error = "Bu kullanıcıyla zaten bağlantınız var"
                    )
                    return@launch
                }
                
                sendConnectionRequestUseCase(
                    fromUserId = currentUser.id,
                    toUserId = targetUser.id,
                    message = message.takeIf { it.isNotBlank() }
                )
                
                loadData() // Refresh data
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Arkadaş isteği gönderilemedi"
                )
            }
        }
    }

    fun acceptFriendRequest(fromUserId: String) {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                acceptConnectionRequestUseCase(fromUserId, currentUser.id)
                loadData() // Refresh data
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Arkadaş isteği kabul edilemedi"
                )
            }
        }
    }

    fun shareReminder(
        reminderId: String,
        friendId: String,
        allowEdit: Boolean = false,
        allowDismiss: Boolean = true,
        shareLocation: Boolean = false,
        message: String? = null
    ) {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                shareReminderUseCase(
                    originalReminderId = reminderId,
                    ownerId = currentUser.id,
                    sharedWithUserId = friendId,
                    allowEdit = allowEdit,
                    allowDismiss = allowDismiss,
                    shareLocation = shareLocation,
                    message = message
                )
                
                loadData() // Refresh data
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Hatırlatıcı paylaşılamadı"
                )
            }
        }
    }

    fun showUserDetails(userId: String) {
        // Handle showing user details dialog or navigation
        // This could open a bottom sheet or navigate to a detailed screen
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun updateConnectionPermissions(
        connectionId: String,
        canSeeLocation: Boolean,
        canSeeReminders: Boolean
    ) {
        viewModelScope.launch {
            try {
                // Find the connection and update it
                val connection = _uiState.value.pendingRequests.find { 
                    it.userId == connectionId.split("_")[0] && 
                    it.connectedUserId == connectionId.split("_")[1] 
                } ?: return@launch
                
                val updatedConnection = connection.copy(
                    canSeeLocation = canSeeLocation,
                    canSeeReminders = canSeeReminders
                )
                
                userRepository.updateConnection(updatedConnection)
                loadData() // Refresh data
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Bağlantı güncellenemedi"
                )
            }
        }
    }

    fun removeConnection(userId: String) {
        viewModelScope.launch {
            try {
                val currentUser = _uiState.value.currentUser ?: return@launch
                
                userRepository.removeConnection(currentUser.id, userId)
                loadData() // Refresh data
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Bağlantı silinemedi"
                )
            }
        }
    }
}
