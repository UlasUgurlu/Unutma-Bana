package com.example.unutmabana.domain.usecase.scheduler

import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.ReminderType
import com.example.unutmabana.domain.usecase.geofence.AddGeofenceUseCase
import com.example.unutmabana.domain.usecase.time.CalculateNextTriggerTimeUseCase
import javax.inject.Inject

/**
 * Hatırlatıcı türüne göre uygun zamanlama işlemini yapan kullanım senaryosu
 */
class ScheduleReminderUseCase @Inject constructor(
    private val addGeofenceUseCase: AddGeofenceUseCase,
    private val scheduleAlarmUseCase: ScheduleAlarmUseCase,
    private val calculateNextTriggerTimeUseCase: CalculateNextTriggerTimeUseCase
) {
    suspend operator fun invoke(reminder: ReminderEntity) {
        when (reminder.type) {
            // Konum tabanlı hatırlatıcı için geofence oluştur
            ReminderType.LOCATION -> {
                reminder.geofence?.let { geofence ->
                    addGeofenceUseCase(reminder.id, geofence)
                }
            }
            
            // Zaman tabanlı hatırlatıcı için alarm zamanla
            ReminderType.TIME -> {
                reminder.schedule?.let { schedule ->
                    // Bir sonraki tetikleme zamanını hesapla
                    val nextTriggerTime = calculateNextTriggerTimeUseCase(schedule)
                    
                    // Zamanı gelince bildirim için alarm ayarla
                    nextTriggerTime?.let {
                        scheduleAlarmUseCase(reminder.id, it)
                    }
                }
            }
            
            // Alışkanlık hatırlatıcısı için de alarm zamanla
            ReminderType.HABIT -> {
                reminder.schedule?.let { schedule ->
                    // Bir sonraki tetikleme zamanını hesapla
                    val nextTriggerTime = calculateNextTriggerTimeUseCase(schedule)
                    
                    // Zamanı gelince bildirim için alarm ayarla
                    nextTriggerTime?.let {
                        scheduleAlarmUseCase(reminder.id, it)
                    }
                }
            }
            
            // QR ve NFC hatırlatıcıları için zamanlama gerekmez,
            // sadece etiket okunduğunda tetiklenirler
            ReminderType.QR, ReminderType.NFC -> {
                // Etiket taraması sonrası hatırlatma zamanlaması
                if (reminder.tagBinding?.scheduleAfterScan == true) {
                    reminder.schedule?.let { schedule ->
                        // Bir sonraki tetikleme zamanını hesapla
                        val nextTriggerTime = calculateNextTriggerTimeUseCase(schedule)
                        
                        // Zamanı gelince bildirim için alarm ayarla
                        nextTriggerTime?.let {
                            scheduleAlarmUseCase(reminder.id, it)
                        }
                    }
                }
            }
        }
    }
}