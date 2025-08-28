package com.example.unutmabana.ui.screens.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.ReminderType
import com.example.unutmabana.domain.usecase.reminder.SaveReminderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateReminderViewModel @Inject constructor(
    private val saveReminderUseCase: SaveReminderUseCase
) : ViewModel() {
    
    fun createReminder(
        title: String,
        notes: String?,
        type: ReminderType
    ) {
        viewModelScope.launch {
            val reminder = ReminderEntity(
                title = title,
                notes = notes,
                type = type,
                isActive = true
            )
            
            saveReminderUseCase(reminder)
        }
    }
}
