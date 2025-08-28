package com.example.unutmabana.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.domain.usecase.user.CreateUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UserRegistrationUiState(
    val name: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val isRegistrationComplete: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class UserRegistrationViewModel @Inject constructor(
    private val createUserUseCase: CreateUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserRegistrationUiState())
    val uiState: StateFlow<UserRegistrationUiState> = _uiState.asStateFlow()

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(
            name = name,
            nameError = null
        )
    }

    fun updateEmail(email: String) {
        _uiState.value = _uiState.value.copy(
            email = email,
            emailError = null
        )
    }

    fun updatePhoneNumber(phoneNumber: String) {
        _uiState.value = _uiState.value.copy(phoneNumber = phoneNumber)
    }

    fun registerUser() {
        val currentState = _uiState.value
        
        // Validate input
        val nameError = if (currentState.name.isBlank()) "Ad soyad gereklidir" else null
        val emailError = if (!isValidEmail(currentState.email)) "Geçerli bir e-posta adresi girin" else null

        if (nameError != null || emailError != null) {
            _uiState.value = currentState.copy(
                nameError = nameError,
                emailError = emailError
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true, error = null)
            
            try {
                createUserUseCase(
                    name = currentState.name.trim(),
                    email = currentState.email.trim().lowercase(),
                    phoneNumber = currentState.phoneNumber.takeIf { it.isNotBlank() },
                    isCurrentUser = true
                )
                
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    isRegistrationComplete = true
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Kayıt sırasında bir hata oluştu: ${e.message}"
                )
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
