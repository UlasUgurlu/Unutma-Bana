package com.example.unutmabana.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.repository.ReminderRepository
import com.example.unutmabana.domain.usecase.analytics.SmartReminderAnalyticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val notificationSoundsEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val smartSchedulingEnabled: Boolean = true,
    val defaultSnoozeMinutes: Int = 15,
    val themeMode: String = "system", // system, light, dark
    val language: String = "tr", // tr, en
    val totalReminders: Int = 0,
    val completedReminders: Int = 0,
    val successRate: Double = 0.0,
    val dailyAverage: Double = 0.0,
    val showSnoozeDialog: Boolean = false,
    val showThemeDialog: Boolean = false,
    val showLanguageDialog: Boolean = false,
    val showClearDataDialog: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val analyticsUseCase: SmartReminderAnalyticsUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadStatistics()
    }
    
    private fun loadStatistics() {
        viewModelScope.launch {
            try {
                val allReminders = reminderRepository.getAllReminders().first()
                val completedReminders = reminderRepository.getCompletedReminders().first()
                val successRate = analyticsUseCase.calculateSuccessRate()
                
                val dailyAverage = if (allReminders.isNotEmpty()) {
                    val oldestReminderTime = allReminders.minByOrNull { it.createdAt }?.createdAt ?: System.currentTimeMillis()
                    val daysSinceFirst = ((System.currentTimeMillis() - oldestReminderTime) / (24 * 60 * 60 * 1000)).coerceAtLeast(1)
                    allReminders.size.toDouble() / daysSinceFirst
                } else {
                    0.0
                }
                
                _uiState.value = _uiState.value.copy(
                    totalReminders = allReminders.size,
                    completedReminders = completedReminders.size,
                    successRate = successRate,
                    dailyAverage = dailyAverage
                )
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun toggleNotificationSounds() {
        _uiState.value = _uiState.value.copy(
            notificationSoundsEnabled = !_uiState.value.notificationSoundsEnabled
        )
        // Save to preferences
    }
    
    fun toggleVibration() {
        _uiState.value = _uiState.value.copy(
            vibrationEnabled = !_uiState.value.vibrationEnabled
        )
        // Save to preferences
    }
    
    fun toggleSmartScheduling() {
        _uiState.value = _uiState.value.copy(
            smartSchedulingEnabled = !_uiState.value.smartSchedulingEnabled
        )
        // Save to preferences
    }
    
    fun showSnoozeTimeDialog() {
        _uiState.value = _uiState.value.copy(showSnoozeDialog = true)
    }
    
    fun hideSnoozeTimeDialog() {
        _uiState.value = _uiState.value.copy(showSnoozeDialog = false)
    }
    
    fun setSnoozeTime(minutes: Int) {
        _uiState.value = _uiState.value.copy(defaultSnoozeMinutes = minutes)
        // Save to preferences
    }
    
    fun showThemeDialog() {
        _uiState.value = _uiState.value.copy(showThemeDialog = true)
    }
    
    fun hideThemeDialog() {
        _uiState.value = _uiState.value.copy(showThemeDialog = false)
    }
    
    fun setTheme(theme: String) {
        _uiState.value = _uiState.value.copy(themeMode = theme)
        // Save to preferences and apply theme
    }
    
    fun showLanguageDialog() {
        _uiState.value = _uiState.value.copy(showLanguageDialog = true)
    }
    
    fun hideLanguageDialog() {
        _uiState.value = _uiState.value.copy(showLanguageDialog = false)
    }
    
    fun setLanguage(language: String) {
        _uiState.value = _uiState.value.copy(language = language)
        // Save to preferences and apply language
    }
    
    fun showClearDataDialog() {
        _uiState.value = _uiState.value.copy(showClearDataDialog = true)
    }
    
    fun hideClearDataDialog() {
        _uiState.value = _uiState.value.copy(showClearDataDialog = false)
    }
    
    fun clearAllData() {
        viewModelScope.launch {
            try {
                // Clear all reminders
                val allReminders = reminderRepository.getAllReminders().first()
                allReminders.forEach { reminder ->
                    reminderRepository.deleteReminder(reminder.id)
                }
                
                // Refresh statistics
                loadStatistics()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
        context.startActivity(intent)
    }
    
    fun exportData() {
        viewModelScope.launch {
            try {
                // Implement data export functionality
                // This could create a JSON file with all reminders
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun importData() {
        viewModelScope.launch {
            try {
                // Implement data import functionality
                // This could read a JSON file and restore reminders
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun openPrivacyPolicy() {
        // Open privacy policy URL or show dialog
    }
    
    fun openLicenses() {
        // Show open source licenses
    }
}
