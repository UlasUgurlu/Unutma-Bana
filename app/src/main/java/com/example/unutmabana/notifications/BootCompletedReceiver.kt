package com.example.unutmabana.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Cihaz yeniden başlatıldığında çalışan ve alarmları yeniden planlayan alıcı
 */
class BootCompletedReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.i(TAG, "Device boot completed - scheduling reminders")
            // TODO: Re-schedule all active reminders
            // For now, just log that boot was completed
        }
    }
    
    companion object {
        private const val TAG = "BootCompletedReceiver"
    }
}