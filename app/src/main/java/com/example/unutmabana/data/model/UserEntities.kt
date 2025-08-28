package com.example.unutmabana.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.example.unutmabana.data.local.Converters
import java.util.UUID

/**
 * Kullanıcı bilgilerini içeren entity sınıfı
 */
@Entity(tableName = "users")
@TypeConverters(Converters::class)
data class UserEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val email: String? = null,
    val phoneNumber: String? = null,
    val profileImageUrl: String? = null,
    val isCurrentUser: Boolean = false,
    val shareLocation: Boolean = false,
    val shareReminders: Boolean = false,
    val lastKnownLatitude: Double? = null,
    val lastKnownLongitude: Double? = null,
    val lastLocationUpdate: Long? = null,
    val connectionStatus: ConnectionStatus = ConnectionStatus.OFFLINE,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Kullanıcı bağlantı durumu
 */
enum class ConnectionStatus {
    ONLINE,
    OFFLINE,
    AWAY,
    BUSY
}

/**
 * Kullanıcılar arası bağlantı bilgilerini içeren entity
 */
@Entity(
    tableName = "user_connections",
    primaryKeys = ["userId", "connectedUserId"]
)
data class UserConnectionEntity(
    val userId: String,
    val connectedUserId: String,
    val connectionType: ConnectionType = ConnectionType.FRIEND,
    val isAccepted: Boolean = false,
    val canSeeLocation: Boolean = false,
    val canSeeReminders: Boolean = false,
    val nickname: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Bağlantı türü
 */
enum class ConnectionType {
    FRIEND,
    FAMILY,
    COLLEAGUE,
    ROOMMATE
}

/**
 * Paylaşılan hatırlatıcı bilgilerini içeren entity
 */
@Entity(tableName = "shared_reminders")
@TypeConverters(Converters::class)
data class SharedReminderEntity(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val originalReminderId: String,
    val ownerId: String,
    val sharedWithUserId: String,
    val shareType: ShareType = ShareType.VIEW_ONLY,
    val isAccepted: Boolean = false,
    val canEdit: Boolean = false,
    val canComplete: Boolean = false,
    val expiresAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Paylaşım türü
 */
enum class ShareType {
    VIEW_ONLY,
    COLLABORATE,
    DELEGATE
}

/**
 * Kullanıcı konumu için geçici veri sınıfı
 */
data class UserLocation(
    val userId: String,
    val userName: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val timestamp: Long,
    val address: String? = null
)

/**
 * Kullanıcı bilgileri ve bağlantı durumu için görünüm sınıfı
 * Geçici olarak basitleştirildi - sadece temel kullanıcı bilgileri
 */
typealias UserWithConnection = UserEntity
