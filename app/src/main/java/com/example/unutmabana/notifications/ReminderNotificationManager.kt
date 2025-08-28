package com.example.unutmabana.notifications

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.unutmabana.R
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.repository.ReminderRepository
import com.example.unutmabana.domain.usecase.time.CalculateNextTriggerTimeUseCase
import com.example.unutmabana.ui.MainActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hatırlatıcı bildirimlerini yöneten sınıf
 */
@Singleton
class ReminderNotificationManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val reminderRepository: ReminderRepository,
    private val calculateNextTriggerTimeUseCase: CalculateNextTriggerTimeUseCase
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    /**
     * Verilen ID'ye sahip hatırlatıcı için bildirim gösterir
     */
    suspend fun showReminderNotification(reminderId: String) {
        val reminder = reminderRepository.getReminderById(reminderId).firstOrNull() ?: return
        
        // Bildirim içeriğini oluştur
        val notification = createReminderNotification(reminder)
        
        // Bildirimi göster
        notificationManager.notify(reminderId.hashCode(), notification)
        
        // Sonraki tetikleme zamanını hesapla ve güncelle
        reminder.schedule?.let { schedule ->
            val nextTriggerTime = calculateNextTriggerTimeUseCase(schedule)
            if (nextTriggerTime != null) {
                reminderRepository.updateNextTriggerTime(reminderId, nextTriggerTime)
            }
        }
    }
    
    /**
     * Hatırlatıcı için bildirim oluşturur
     */
    private fun createReminderNotification(reminder: ReminderEntity): Notification {
        // Ana ekrana giden intent
        val contentIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(NotificationConstants.EXTRA_REMINDER_ID, reminder.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            reminder.id.hashCode(),
            contentIntent,
            flags
        )
        
        // Tamamla aksiyonu
        val completeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationConstants.ACTION_COMPLETE
            putExtra(NotificationConstants.EXTRA_REMINDER_ID, reminder.id)
        }
        
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode() + 1,
            completeIntent,
            flags
        )
        
        // Ertele aksiyonu
        val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = NotificationConstants.ACTION_SNOOZE
            putExtra(NotificationConstants.EXTRA_REMINDER_ID, reminder.id)
        }
        
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode() + 2,
            snoozeIntent,
            flags
        )
        
        // Bildirimi oluştur
        return NotificationCompat.Builder(context, reminder.channel)
            .setSmallIcon(R.drawable.ic_notification) 
            .setContentTitle(reminder.title)
            .setContentText(reminder.notes ?: "")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentPendingIntent)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_complete,
                context.getString(R.string.action_complete),
                completePendingIntent
            )
            .addAction(
                R.drawable.ic_snooze,
                context.getString(R.string.action_snooze),
                snoozePendingIntent
            )
            .build()
    }
}