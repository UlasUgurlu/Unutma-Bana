package com.example.unutmabana.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.core.app.NotificationCompat
import android.util.Log
import com.example.unutmabana.R
import com.example.unutmabana.ui.MainActivity
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Geofence olaylarını dinleyen ve tetiklendiğinde bildirimleri gösteren alıcı
 */
class GeofenceBroadcastReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == GeofenceManager.ACTION_GEOFENCE_EVENT) {
            val geofencingEvent = GeofencingEvent.fromIntent(intent)
            
            if (geofencingEvent?.hasError() == true) {
                val errorMessage = GeofenceStatusCodes.getStatusCodeString(geofencingEvent.errorCode)
                Log.e(TAG, "Geofence Error: $errorMessage")
                return
            }
            
            // Geofence geçiş türünü al
            val geofenceTransition = geofencingEvent?.geofenceTransition
            
            // Tetiklenen geofence'leri işle
            if (geofenceTransition == Geofence.GEOFENCE_TRANSITION_ENTER ||
                geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT) {
                
                // Tetiklenen geofence'lerin listesini al
                val triggeringGeofences = geofencingEvent.triggeringGeofences
                
                // Her bir tetiklenen geofence için bildirim göster
                triggeringGeofences?.forEach { geofence ->
                    val reminderId = geofence.requestId
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            // Create a simple notification without dependency injection
                            showSimpleNotification(context, reminderId)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error showing notification", e)
                        }
                    }
                }
            }
        }
    }
    
    private fun showSimpleNotification(context: Context, reminderId: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, "reminder_channel")
            .setContentTitle("Konum Hatırlatıcısı")
            .setContentText("Belirlediğiniz konuma ulaştınız!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
            
        notificationManager.notify(reminderId.hashCode(), notification)
    }
    
    companion object {
        private const val TAG = "GeofenceReceiver"
    }
}