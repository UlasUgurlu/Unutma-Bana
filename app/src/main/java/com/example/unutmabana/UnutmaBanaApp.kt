package com.example.unutmabana

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.unutmabana.notifications.NotificationConstants
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class UnutmaBanaApp : Application(), Configuration.Provider {
    
    @Inject
    lateinit var workerFactory: HiltWorkerFactory
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        // Demo user initialization removed for production
    }
    
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Genel bildirim kanalı
            val generalChannel = NotificationChannel(
                NotificationConstants.CHANNEL_GENERAL,
                getString(R.string.channel_general_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.channel_general_description)
            }
            
            // Sağlık bildirimleri kanalı
            val healthChannel = NotificationChannel(
                NotificationConstants.CHANNEL_HEALTH,
                getString(R.string.channel_health_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = getString(R.string.channel_health_description)
            }
            
            // Alışveriş bildirimleri kanalı
            val shoppingChannel = NotificationChannel(
                NotificationConstants.CHANNEL_SHOPPING,
                getString(R.string.channel_shopping_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.channel_shopping_description)
            }
            
            // Alışkanlık bildirimleri kanalı
            val habitChannel = NotificationChannel(
                NotificationConstants.CHANNEL_HABIT,
                getString(R.string.channel_habit_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.channel_habit_description)
            }
            
            notificationManager.createNotificationChannels(
                listOf(generalChannel, healthChannel, shoppingChannel, habitChannel)
            )
        }
    }
}