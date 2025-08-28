package com.example.unutmabana.domain.usecase.suggestions

import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.ReminderType
import com.example.unutmabana.data.model.ScheduleData
import com.example.unutmabana.data.model.RepeatType
import com.example.unutmabana.domain.usecase.analytics.SmartReminderAnalyticsUseCase
import javax.inject.Inject

data class ReminderSuggestion(
    val title: String,
    val description: String,
    val type: ReminderType,
    val suggestedTime: Int? = null, // Hour of day
    val priority: Int = 1 // 1-5, 5 being highest
)

/**
 * Kullanıcı davranışlarına göre akıllı hatırlatıcı önerileri sunan kullanım senaryosu
 */
class SmartSuggestionUseCase @Inject constructor(
    private val analyticsUseCase: SmartReminderAnalyticsUseCase
) {
    
    suspend fun generateSuggestions(): List<ReminderSuggestion> {
        val suggestions = mutableListOf<ReminderSuggestion>()
        
        // Sağlık önerileri
        suggestions.addAll(getHealthSuggestions())
        
        // Günlük rutinler
        suggestions.addAll(getDailyRoutineSuggestions())
        
        // Alışkanlık önerileri
        suggestions.addAll(getHabitSuggestions())
        
        // Optimal zamanları analiz et
        val optimalTimes = analyticsUseCase.getOptimalReminderTimes()
        
        // Önerileri optimal zamanlara göre güncelle
        return suggestions.map { suggestion ->
            if (suggestion.suggestedTime == null && optimalTimes.isNotEmpty()) {
                suggestion.copy(suggestedTime = optimalTimes.random())
            } else {
                suggestion
            }
        }.sortedByDescending { it.priority }
    }
    
    private fun getHealthSuggestions(): List<ReminderSuggestion> {
        return listOf(
            ReminderSuggestion(
                title = "Su İç",
                description = "Günde 8 bardak su içmeyi unutma",
                type = ReminderType.TIME,
                suggestedTime = 9,
                priority = 5
            ),
            ReminderSuggestion(
                title = "İlaç Al",
                description = "Düzenli ilaç alımını hatırlat",
                type = ReminderType.TIME,
                suggestedTime = 8,
                priority = 5
            ),
            ReminderSuggestion(
                title = "Egzersiz Yap",
                description = "Günlük 30 dakika egzersiz",
                type = ReminderType.TIME,
                suggestedTime = 18,
                priority = 4
            ),
            ReminderSuggestion(
                title = "Göz Dinlendirme",
                description = "Bilgisayar başında çalışırken göz molası",
                type = ReminderType.TIME,
                suggestedTime = 14,
                priority = 3
            )
        )
    }
    
    private fun getDailyRoutineSuggestions(): List<ReminderSuggestion> {
        return listOf(
            ReminderSuggestion(
                title = "Günlük Hedefler",
                description = "Günün başında hedeflerini gözden geçir",
                type = ReminderType.TIME,
                suggestedTime = 8,
                priority = 4
            ),
            ReminderSuggestion(
                title = "Öğle Molası",
                description = "Öğle yemeği molası ver",
                type = ReminderType.TIME,
                suggestedTime = 12,
                priority = 3
            ),
            ReminderSuggestion(
                title = "Telefon Sessiz",
                description = "Toplantı sırasında telefonu sessize al",
                type = ReminderType.LOCATION,
                priority = 3
            ),
            ReminderSuggestion(
                title = "Anahtarları Al",
                description = "Evden çıkarken anahtarları almayı unutma",
                type = ReminderType.LOCATION,
                priority = 4
            )
        )
    }
    
    private fun getHabitSuggestions(): List<ReminderSuggestion> {
        return listOf(
            ReminderSuggestion(
                title = "Kitap Oku",
                description = "Günde 15 dakika kitap okuma alışkanlığı",
                type = ReminderType.HABIT,
                suggestedTime = 21,
                priority = 3
            ),
            ReminderSuggestion(
                title = "Meditasyon",
                description = "Günlük 10 dakika meditasyon",
                type = ReminderType.HABIT,
                suggestedTime = 7,
                priority = 4
            ),
            ReminderSuggestion(
                title = "Günlük Tut",
                description = "Günün sonunda günlük yaz",
                type = ReminderType.HABIT,
                suggestedTime = 22,
                priority = 2
            ),
            ReminderSuggestion(
                title = "Ders Çalış",
                description = "Günlük 2 saat ders çalışma",
                type = ReminderType.HABIT,
                suggestedTime = 19,
                priority = 4
            )
        )
    }
    
    /**
     * Önerilen hatırlatıcıyı gerçek hatırlatıcı entity'sine dönüştürür
     */
    fun suggestionToReminder(suggestion: ReminderSuggestion): ReminderEntity {
        val schedule = suggestion.suggestedTime?.let { hour ->
            ScheduleData(
                timeOfDay = hour * 60 * 60 * 1000L, // Hour to milliseconds
                daysOfWeek = listOf(1, 2, 3, 4, 5, 6, 7), // Every day
                repeatType = RepeatType.DAILY,
                repeatInterval = 1,
                startDate = System.currentTimeMillis(),
                endDate = null
            )
        }
        
        return ReminderEntity(
            title = suggestion.title,
            notes = suggestion.description,
            type = suggestion.type,
            schedule = schedule,
            channel = when (suggestion.type) {
                ReminderType.TIME -> "general"
                ReminderType.HABIT -> "habit"
                else -> "general"
            }
        )
    }
}
