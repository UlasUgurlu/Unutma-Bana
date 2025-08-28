package com.example.unutmabana.domain.usecase.time

import com.example.unutmabana.data.model.RepeatType
import com.example.unutmabana.data.model.ScheduleData
import java.util.Calendar
import javax.inject.Inject

/**
 * Bir sonraki hatırlatma zamanını hesaplayan kullanım senaryosu
 */
class CalculateNextTriggerTimeUseCase @Inject constructor() {
    
    operator fun invoke(schedule: ScheduleData, fromTime: Long = System.currentTimeMillis()): Long? {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = fromTime
        }
        
        return when (schedule.repeatType) {
            RepeatType.ONCE -> {
                // Tek seferlik hatırlatıcı için sadece belirtilen zaman
                schedule.startDate?.let { startDate ->
                    schedule.timeOfDay?.let { timeOfDay ->
                        val startCalendar = Calendar.getInstance().apply {
                            timeInMillis = startDate
                            
                            // Günün saatini ayarla
                            val hour = timeOfDay / (60 * 60 * 1000)
                            val minute = (timeOfDay % (60 * 60 * 1000)) / (60 * 1000)
                            set(Calendar.HOUR_OF_DAY, hour.toInt())
                            set(Calendar.MINUTE, minute.toInt())
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        
                        if (startCalendar.timeInMillis > fromTime) {
                            startCalendar.timeInMillis
                        } else {
                            null // Zaten geçmiş
                        }
                    }
                }
            }
            
            RepeatType.DAILY -> {
                // Günlük tekrar
                schedule.timeOfDay?.let { timeOfDay ->
                    val nextCalendar = Calendar.getInstance().apply {
                        // Günün saatini ayarla
                        val hour = timeOfDay / (60 * 60 * 1000)
                        val minute = (timeOfDay % (60 * 60 * 1000)) / (60 * 1000)
                        set(Calendar.HOUR_OF_DAY, hour.toInt())
                        set(Calendar.MINUTE, minute.toInt())
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    
                    // Eğer bugünün saati geçtiyse yarına ayarla
                    if (nextCalendar.timeInMillis <= fromTime) {
                        nextCalendar.add(Calendar.DAY_OF_YEAR, 1)
                    }
                    
                    // Tekrar aralığını kontrol et
                    schedule.repeatInterval?.let { interval ->
                        if (interval > 1) {
                            // Her X günde bir tekrarlanıyor
                            while ((nextCalendar.get(Calendar.DAY_OF_YEAR) - calendar.get(Calendar.DAY_OF_YEAR)) % interval != 0) {
                                nextCalendar.add(Calendar.DAY_OF_YEAR, 1)
                            }
                        }
                    }
                    
                    nextCalendar.timeInMillis
                }
            }
            
            RepeatType.WEEKLY -> {
                // Haftalık tekrar
                schedule.timeOfDay?.let { timeOfDay ->
                    schedule.daysOfWeek?.let { daysOfWeek ->
                        if (daysOfWeek.isEmpty()) return null
                        
                        val nextCalendar = Calendar.getInstance().apply {
                            // Günün saatini ayarla
                            val hour = timeOfDay / (60 * 60 * 1000)
                            val minute = (timeOfDay % (60 * 60 * 1000)) / (60 * 1000)
                            set(Calendar.HOUR_OF_DAY, hour.toInt())
                            set(Calendar.MINUTE, minute.toInt())
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        
                        // Bugünün haftanın günü (1-7, Pazartesi=1)
                        val today = nextCalendar.get(Calendar.DAY_OF_WEEK)
                        val correctedToday = if (today == Calendar.SUNDAY) 7 else today - 1
                        
                        // Gelecekteki ilk uygun günü bul
                        var daysToAdd = 0
                        var foundNextDay = false
                        
                        // En fazla 7 gün kontrol et
                        for (i in 0 until 7) {
                            val checkDay = (correctedToday + i) % 7 + 1 // 1-7 aralığında
                            if (daysOfWeek.contains(checkDay)) {
                                if (i == 0 && nextCalendar.timeInMillis > fromTime) {
                                    // Bugün ve henüz zamanı gelmemiş
                                    foundNextDay = true
                                    break
                                } else if (i > 0) {
                                    // Gelecekteki bir gün
                                    daysToAdd = i
                                    foundNextDay = true
                                    break
                                }
                            }
                        }
                        
                        if (!foundNextDay) {
                            // Bu hafta uygun bir gün bulunamadı, sonraki haftaya geç
                            daysOfWeek.sorted().firstOrNull()?.let { firstDayOfWeek ->
                                val daysUntilNextWeek = 7 - correctedToday + firstDayOfWeek
                                daysToAdd = daysUntilNextWeek
                            }
                        }
                        
                        // Tarihi ayarla
                        nextCalendar.add(Calendar.DAY_OF_YEAR, daysToAdd)
                        
                        // Tekrar aralığını kontrol et (her X haftada bir)
                        schedule.repeatInterval?.let { interval ->
                            if (interval > 1) {
                                // İlk tetiklemeyi atla, zaten en yakın günü hesapladık
                                // Bir sonraki tetikleme için hafta aralığını ayarla
                                // Bu kısım ilerideki tetiklemeler için mantık içermelidir
                            }
                        }
                        
                        nextCalendar.timeInMillis
                    }
                }
            }
            
            RepeatType.MONTHLY -> {
                // Aylık tekrar
                // Benzer bir mantıkla aylık tekrarlamayı hesaplayabiliriz
                // Bu kısmı uygulamanızın gereksinimlerine göre doldurabilirsiniz
                null
            }
            
            RepeatType.CUSTOM -> {
                // Özel tekrar
                // Özel tekrar mantığını uygulamanızın gereksinimlerine göre doldurabilirsiniz
                null
            }
        }
    }
}