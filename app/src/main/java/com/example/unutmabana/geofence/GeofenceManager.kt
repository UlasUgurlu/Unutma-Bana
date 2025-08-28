package com.example.unutmabana.geofence

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Geofence işlemlerini yöneten sınıf
 */
@Singleton
class GeofenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val geofencingClient: GeofencingClient = LocationServices.getGeofencingClient(context)
    
    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        intent.action = ACTION_GEOFENCE_EVENT
        // FLAG_MUTABLE veya FLAG_IMMUTABLE Android 12+ için gerekli
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        PendingIntent.getBroadcast(context, 0, intent, flags)
    }
    
    /**
     * Yeni bir geofence ekler
     */
    suspend fun addGeofence(
        id: String,
        latitude: Double,
        longitude: Double,
        radius: Float,
        expirationTimeMillis: Long? = null,
        transitionTypes: Int = Geofence.GEOFENCE_TRANSITION_ENTER,
        initialTrigger: Int = GeofencingRequest.INITIAL_TRIGGER_ENTER
    ) {
        val geofence = Geofence.Builder()
            .setRequestId(id)
            .setCircularRegion(latitude, longitude, radius)
            .setTransitionTypes(transitionTypes)
            .setExpirationDuration(expirationTimeMillis ?: Geofence.NEVER_EXPIRE)
            .build()
            
        val request = GeofencingRequest.Builder()
            .setInitialTrigger(initialTrigger)
            .addGeofence(geofence)
            .build()
            
        try {
            geofencingClient.addGeofences(request, geofencePendingIntent).await()
        } catch (e: SecurityException) {
            throw e
        } catch (e: Exception) {
            throw e
        }
    }
    
    /**
     * Bir geofence'i kaldırır
     */
    suspend fun removeGeofence(id: String) {
        try {
            geofencingClient.removeGeofences(listOf(id)).await()
        } catch (e: Exception) {
            throw e
        }
    }
    
    /**
     * Tüm geofence'leri kaldırır
     */
    suspend fun removeAllGeofences() {
        try {
            geofencingClient.removeGeofences(geofencePendingIntent).await()
        } catch (e: Exception) {
            throw e
        }
    }
    
    companion object {
        const val ACTION_GEOFENCE_EVENT = "com.example.unutmabana.ACTION_GEOFENCE_EVENT"
    }
}