package com.example.unutmabana.firebase

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.unutmabana.R
import com.example.unutmabana.data.repository.UserRepository
import com.example.unutmabana.notifications.NotificationConstants
import com.example.unutmabana.ui.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class UnutmaBanaFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var userRepository: UserRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        
        // Send token to your server or save locally
        serviceScope.launch {
            try {
                // In a real app, you would send this token to your backend
                // For now, we'll just store it locally if needed
                // userRepository.updateFcmToken(token)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Handle different types of messages
        when (remoteMessage.data["type"]) {
            "friend_request" -> handleFriendRequest(remoteMessage)
            "shared_reminder" -> handleSharedReminder(remoteMessage)
            "location_update" -> handleLocationUpdate(remoteMessage)
            "reminder_notification" -> handleReminderNotification(remoteMessage)
            else -> handleGenericMessage(remoteMessage)
        }
    }

    private fun handleFriendRequest(remoteMessage: RemoteMessage) {
        val fromUserName = remoteMessage.data["from_user_name"] ?: "Someone"
        val fromUserId = remoteMessage.data["from_user_id"] ?: return

        showNotification(
            title = "Yeni Arkadaş İsteği",
            body = "$fromUserName size arkadaş isteği gönderdi",
            channelId = NotificationConstants.CHANNEL_GENERAL,
            data = mapOf(
                "type" to "friend_request",
                "from_user_id" to fromUserId
            )
        )
    }

    private fun handleSharedReminder(remoteMessage: RemoteMessage) {
        val fromUserName = remoteMessage.data["from_user_name"] ?: "Someone"
        val reminderTitle = remoteMessage.data["reminder_title"] ?: "Hatırlatıcı"

        showNotification(
            title = "Paylaşılan Hatırlatıcı",
            body = "$fromUserName sizinle '$reminderTitle' hatırlatıcısını paylaştı",
            channelId = NotificationConstants.CHANNEL_GENERAL,
            data = remoteMessage.data.toMap()
        )
    }

    private fun handleLocationUpdate(remoteMessage: RemoteMessage) {
        // Handle location updates silently or show minimal notification
        // Usually these are processed in the background
    }

    private fun handleReminderNotification(remoteMessage: RemoteMessage) {
        val title = remoteMessage.data["title"] ?: "Hatırlatıcı"
        val body = remoteMessage.data["body"] ?: "Hatırlatıcınız var"

        showNotification(
            title = title,
            body = body,
            channelId = NotificationConstants.CHANNEL_GENERAL,
            data = remoteMessage.data.toMap()
        )
    }

    private fun handleGenericMessage(remoteMessage: RemoteMessage) {
        remoteMessage.notification?.let { notification ->
            showNotification(
                title = notification.title ?: "Unutma Bana",
                body = notification.body ?: "Yeni bildiriminiz var",
                channelId = NotificationConstants.CHANNEL_GENERAL,
                data = remoteMessage.data.toMap()
            )
        }
    }

    private fun showNotification(
        title: String,
        body: String,
        channelId: String,
        data: Map<String, String> = emptyMap()
    ) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create notification channel if needed
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Firebase Messages",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            // Add data as extras
            data.forEach { (key, value) ->
                putExtra(key, value)
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
