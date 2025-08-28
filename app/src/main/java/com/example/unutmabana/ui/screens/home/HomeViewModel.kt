package com.example.unutmabana.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.repository.ReminderRepository
import com.example.unutmabana.domain.model.ReminderFilter
import com.example.unutmabana.domain.usecase.analytics.SmartReminderAnalyticsUseCase
import com.example.unutmabana.domain.usecase.reminder.GetRemindersUseCase
import com.example.unutmabana.domain.usecase.reminder.SaveReminderUseCase
import com.example.unutmabana.domain.usecase.suggestions.ReminderSuggestion
import com.example.unutmabana.domain.usecase.suggestions.SmartSuggestionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val reminders: List<ReminderEntity> = emptyList(),
    val suggestions: List<ReminderSuggestion> = emptyList(),
    val analytics: List<Pair<String, String>> = emptyList(),
    val successRate: Double? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRemindersUseCase: GetRemindersUseCase,
    private val saveReminderUseCase: SaveReminderUseCase,
    private val smartSuggestionUseCase: SmartSuggestionUseCase,
    private val analyticsUseCase: SmartReminderAnalyticsUseCase,
    private val reminderRepository: ReminderRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadUpcomingReminders()
    }
    
    fun loadDashboardData() {
        viewModelScope.launch {
            try {
                // Load suggestions
                val suggestions = smartSuggestionUseCase.generateSuggestions()
                
                // Load analytics
                val successRate = analyticsUseCase.calculateSuccessRate()
                val allReminders = getRemindersUseCase(ReminderFilter.ALL)
                
                allReminders.collect { reminders ->
                    val activeCount = reminders.count { it.isActive && !it.isCompleted }
                    val completedCount = reminders.count { it.isCompleted }
                    val totalCount = reminders.size
                    
                    val analytics = listOf(
                        "Aktif" to activeCount.toString(),
                        "Tamamlanan" to completedCount.toString(),
                        "Toplam" to totalCount.toString()
                    )
                    
                    _uiState.value = _uiState.value.copy(
                        suggestions = suggestions,
                        analytics = analytics,
                        successRate = successRate
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Veriler yüklenirken hata: ${e.message}"
                )
            }
        }
    }
    
    fun loadUpcomingReminders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase(ReminderFilter.UPCOMING)
                .collect { reminders ->
                    _uiState.value = _uiState.value.copy(
                        reminders = reminders,
                        isLoading = false
                    )
                }
        }
    }
    
    fun loadCompletedReminders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            getRemindersUseCase(ReminderFilter.COMPLETED)
                .collect { reminders ->
                    _uiState.value = _uiState.value.copy(
                        reminders = reminders,
                        isLoading = false
                    )
                }
        }
    }
    
    fun acceptSuggestion(suggestion: ReminderSuggestion) {
        viewModelScope.launch {
            try {
                val reminder = smartSuggestionUseCase.suggestionToReminder(suggestion)
                saveReminderUseCase(reminder)
                
                // Remove accepted suggestion from list
                val updatedSuggestions = _uiState.value.suggestions.filter { it != suggestion }
                _uiState.value = _uiState.value.copy(suggestions = updatedSuggestions)
                
                // Refresh reminders
                loadUpcomingReminders()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Öneri eklenirken hata: ${e.message}"
                )
            }
        }
    }
    
    fun toggleReminderComplete(reminder: ReminderEntity) {
        viewModelScope.launch {
            try {
                if (!reminder.isCompleted) {
                    reminderRepository.markReminderCompleted(
                        reminderId = reminder.id,
                        completionTime = System.currentTimeMillis()
                    )
                }
                
                // Refresh data
                loadUpcomingReminders()
                loadDashboardData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Hatırlatıcı güncellenirken hata: ${e.message}"
                )
            }
        }
    }
}
