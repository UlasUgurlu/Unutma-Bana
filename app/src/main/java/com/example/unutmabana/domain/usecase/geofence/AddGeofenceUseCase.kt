package com.example.unutmabana.domain.usecase.geofence

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import com.example.unutmabana.data.model.GeofenceData
import com.example.unutmabana.geofence.GeofenceBroadcastReceiver
import com.example.unutmabana.geofence.GeofenceManager
import javax.inject.Inject

/**
 * Konum tabanlı hatırlatıcı için geofence oluşturan kullanım senaryosu
 */
class AddGeofenceUseCase @Inject constructor(
    private val geofenceManager: GeofenceManager
) {
    suspend operator fun invoke(reminderId: String, geofenceData: GeofenceData): Result<Unit> {
        return try {
            geofenceManager.addGeofence(
                id = reminderId,
                latitude = geofenceData.latitude,
                longitude = geofenceData.longitude,
                radius = geofenceData.radius,
                expirationTimeMillis = null, // Süresiz
                transitionTypes = getTransitionTypes(geofenceData),
                initialTrigger = getInitialTriggers(geofenceData)
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun getTransitionTypes(geofenceData: GeofenceData): Int {
        var transitionTypes = 0
        if (geofenceData.triggerOnEnter) {
            transitionTypes = transitionTypes or com.google.android.gms.location.Geofence.GEOFENCE_TRANSITION_ENTER
        }
        if (geofenceData.triggerOnExit) {
            transitionTypes = transitionTypes or com.google.android.gms.location.Geofence.GEOFENCE_TRANSITION_EXIT
        }
        return transitionTypes
    }
    
    private fun getInitialTriggers(geofenceData: GeofenceData): Int {
        var initialTriggers = 0
        if (geofenceData.triggerOnEnter) {
            initialTriggers = initialTriggers or com.google.android.gms.location.GeofencingRequest.INITIAL_TRIGGER_ENTER
        }
        return initialTriggers
    }
}