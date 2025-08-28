package com.example.unutmabana.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReminderDetailUiState(
    val reminder: ReminderEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ReminderDetailViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ReminderDetailUiState())
    val uiState: StateFlow<ReminderDetailUiState> = _uiState.asStateFlow()
    
    private var currentReminderId: String? = null
    
    fun loadReminder(reminderId: String) {
        currentReminderId = reminderId
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            reminderRepository.getReminderById(reminderId)
                .collect { reminder ->
                    _uiState.value = _uiState.value.copy(
                        reminder = reminder,
                        isLoading = false
                    )
                }
        }
    }
    
    fun deleteReminder() {
        currentReminderId?.let { id ->
            viewModelScope.launch {
                try {
                    reminderRepository.deleteReminder(id)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Hatırlatıcı silinemedi: ${e.message}"
                    )
                }
            }
        }
    }
    
    fun toggleReminderStatus() {
        currentReminderId?.let { id ->
            _uiState.value.reminder?.let { reminder ->
                viewModelScope.launch {
                    try {
                        reminderRepository.updateReminderActiveStatus(
                            id,
                            !reminder.isActive
                        )
                    } catch (e: Exception) {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Durum değiştirilemedi: ${e.message}"
                        )
                    }
                }
            }
        }
    }
}
