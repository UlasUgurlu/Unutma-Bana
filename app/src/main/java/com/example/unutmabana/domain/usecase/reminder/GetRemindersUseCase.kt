package com.example.unutmabana.domain.usecase.reminder

import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.repository.ReminderRepository
import com.example.unutmabana.domain.model.ReminderFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Hatırlatıcıları getirmek için kullanım senaryosu
 */
class GetRemindersUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    operator fun invoke(filter: ReminderFilter = ReminderFilter.ACTIVE): Flow<List<ReminderEntity>> {
        return when (filter) {
            ReminderFilter.ALL -> reminderRepository.getAllReminders()
            ReminderFilter.ACTIVE -> reminderRepository.getActiveReminders()
            ReminderFilter.UPCOMING -> reminderRepository.getUpcomingReminders()
            ReminderFilter.COMPLETED -> reminderRepository.getCompletedReminders()
        }
    }
}