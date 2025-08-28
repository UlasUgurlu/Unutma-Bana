package com.example.unutmabana.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Bildirim aksiyonlarını işleyen alıcı
 */
class NotificationActionReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(NotificationConstants.EXTRA_REMINDER_ID) ?: return
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Bildirimi kapat
        notificationManager.cancel(reminderId.hashCode())
        
        when (intent.action) {
            NotificationConstants.ACTION_COMPLETE -> {
                Log.i(TAG, "Completing reminder: $reminderId")
                // TODO: Mark reminder as completed
            }
            
            NotificationConstants.ACTION_SNOOZE -> {
                Log.i(TAG, "Snoozing reminder: $reminderId")
                // TODO: Snooze reminder
            }
        }
    }
    
    companion object {
        private const val TAG = "NotificationActionReceiver"
    }
}