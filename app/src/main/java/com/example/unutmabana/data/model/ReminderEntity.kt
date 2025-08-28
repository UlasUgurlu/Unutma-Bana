package com.example.unutmabana.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.unutmabana.data.local.Converters
import java.util.UUID

/**
 * Hatırlatıcı tipi
 */
enum class ReminderType {
    TIME,       // Zamana dayalı hatırlatıcı
    LOCATION,   // Konuma dayalı hatırlatıcı
    QR,         // QR kod bağlantılı hatırlatıcı
    NFC,        // NFC etiketi bağlantılı hatırlatıcı
    HABIT       // Alışkanlık hatırlatıcısı
}

/**
 * Konum bilgilerini içeren veri sınıfı
 */
data class GeofenceData(
    val latitude: Double,
    val longitude: Double,
    val radius: Float,
    val name: String,
    val address: String?,
    val triggerOnEnter: Boolean,
    val triggerOnExit: Boolean
)

/**
 * QR veya NFC etiket bilgilerini içeren veri sınıfı
 */
data class TagBindingData(
    val tagId: String,
    val tagType: TagType,
    val triggerOnScan: Boolean,
    val scheduleAfterScan: Boolean,
    val scheduleDelayMinutes: Int?
)

/**
 * Etiket tipi
 */
enum class TagType {
    QR,
    NFC
}

/**
 * Zamanlama bilgilerini içeren veri sınıfı
 */
data class ScheduleData(
    val timeOfDay: Long?,  // Günün saati (milisaniye olarak, ör: 13:00 = 13*60*60*1000)
    val daysOfWeek: List<Int>?, // Haftanın günleri (1-7, Pazartesi-Pazar)
    val repeatType: RepeatType,
    val repeatInterval: Int?, // Tekrar aralığı (repeatType'a göre değişir)
    val startDate: Long?, // Başlangıç tarihi
    val endDate: Long? // Bitiş tarihi
)

/**
 * Tekrarlama tipi
 */
enum class RepeatType {
    ONCE,       // Bir kez
    DAILY,      // Günlük
    WEEKLY,     // Haftalık
    MONTHLY,    // Aylık
    CUSTOM      // Özel
}

/**
 * Hatırlatıcı entity sınıfı
 */
@Entity(tableName = "reminders")
@TypeConverters(Converters::class)
data class ReminderEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val notes: String? = null,
    val type: ReminderType,
    val schedule: ScheduleData? = null,
    val geofence: GeofenceData? = null,
    val tagBinding: TagBindingData? = null,
    val nextTriggerAt: Long? = null,
    val lastCompletedAt: Long? = null,
    val snoozeMinutesDefault: Int = 15,
    val channel: String = "general",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true,
    val isCompleted: Boolean = false
)