package com.example.unutmabana.domain.usecase.analytics

import com.example.unutmabana.data.repository.ReminderRepository
import kotlinx.coroutines.flow.first
import java.util.*
import javax.inject.Inject

/**
 * Kullanıcı davranışlarını analiz ederek optimal hatırlatma zamanları öneren kullanım senaryosu
 */
class SmartReminderAnalyticsUseCase @Inject constructor(
    private val reminderRepository: ReminderRepository
) {
    
    /**
     * Kullanıcının en çok hatırlatıcıları tamamladığı saatleri analiz eder
     */
    suspend fun getOptimalReminderTimes(): List<Int> {
        val completedReminders = reminderRepository.getCompletedReminders().first()
        
        // Tamamlanan hatırlatıcıların saatlerini grupla
        val hourCounts = mutableMapOf<Int, Int>()
        
        completedReminders.forEach { reminder ->
            reminder.lastCompletedAt?.let { completionTime ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = completionTime
                }
                val hour = calendar.get(Calendar.HOUR_OF_DAY)
                hourCounts[hour] = hourCounts.getOrDefault(hour, 0) + 1
            }
        }
        
        // En çok tamamlanan saatleri döndür (en az 3 tamamlanmış olmalı)
        return hourCounts
            .filter { it.value >= 3 }
            .toList()
            .sortedByDescending { it.second }
            .take(5)
            .map { it.first }
            .sorted()
    }
    
    /**
     * Hatırlatıcı başarı oranını hesaplar
     */
    suspend fun calculateSuccessRate(): Double {
        val allReminders = reminderRepository.getAllReminders().first()
        val completedCount = allReminders.count { it.isCompleted }
        
        return if (allReminders.isNotEmpty()) {
            completedCount.toDouble() / allReminders.size * 100
        } else {
            0.0
        }
    }
    
    /**
     * En başarılı hatırlatıcı türünü bulur
     */
    suspend fun getMostSuccessfulReminderType(): String? {
        val allReminders = reminderRepository.getAllReminders().first()
        
        val typeSuccessRates = allReminders
            .groupBy { it.type }
            .mapValues { (_, reminders) ->
                val total = reminders.size
                val completed = reminders.count { it.isCompleted }
                if (total > 0) completed.toDouble() / total else 0.0
            }
        
        return typeSuccessRates.maxByOrNull { it.value }?.key?.name
    }
    
    /**
     * Haftalık aktivite paternini analiz eder
     */
    suspend fun getWeeklyActivityPattern(): Map<Int, Int> {
        val completedReminders = reminderRepository.getCompletedReminders().first()
        
        val dayOfWeekCounts = mutableMapOf<Int, Int>()
        
        completedReminders.forEach { reminder ->
            reminder.lastCompletedAt?.let { completionTime ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = completionTime
                }
                val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
                dayOfWeekCounts[dayOfWeek] = dayOfWeekCounts.getOrDefault(dayOfWeek, 0) + 1
            }
        }
        
        return dayOfWeekCounts
    }
}
