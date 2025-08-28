package com.example.unutmabana.domain.usecase.reminder

import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.repository.ReminderRepository
import com.example.unutmabana.domain.usecase.scheduler.ScheduleReminderUseCase
import javax.inject.Inject

/**
 * Hatırlatıcıyı kaydetmek ve zamanlamak için kullanım senaryosu
 */
class SaveReminderUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository,
    private val scheduleReminderUseCase: ScheduleReminderUseCase
) {
    suspend operator fun invoke(reminder: ReminderEntity): Result<String> {
        return try {
            // Hatırlatıcıyı veritabanına kaydet
            val reminderId = reminderRepository.saveReminder(reminder)
            
            // Hatırlatıcıyı zamanla (zaman veya konum tabanlıysa)
            if (reminder.isActive) {
                scheduleReminderUseCase(reminder)
            }
            
            Result.success(reminderId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}