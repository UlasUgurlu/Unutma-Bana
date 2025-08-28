package com.example.unutmabana.data.local

import androidx.room.*
import com.example.unutmabana.data.model.*
import kotlinx.coroutines.flow.Flow

/**
 * Kullanıcı veritabanı işlemleri için DAO
 */
@Dao
interface UserDao {

    // User operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    fun getCurrentUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 0 ORDER BY name ASC")
    fun getAllOtherUsers(): Flow<List<UserEntity>>

    @Query("UPDATE users SET isCurrentUser = 0")
    suspend fun clearCurrentUser()

    @Query("UPDATE users SET isCurrentUser = 1 WHERE id = :userId")
    suspend fun setCurrentUser(userId: String)

    @Query("UPDATE users SET lastKnownLatitude = :latitude, lastKnownLongitude = :longitude, lastLocationUpdate = :timestamp WHERE id = :userId")
    suspend fun updateUserLocation(userId: String, latitude: Double, longitude: Double, timestamp: Long)

    @Query("UPDATE users SET connectionStatus = :status WHERE id = :userId")
    suspend fun updateConnectionStatus(userId: String, status: ConnectionStatus)

    // User Connection operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConnection(connection: UserConnectionEntity)

    @Update
    suspend fun updateConnection(connection: UserConnectionEntity)

    @Query("DELETE FROM user_connections WHERE userId = :userId AND connectedUserId = :connectedUserId")
    suspend fun deleteConnection(userId: String, connectedUserId: String)

    @Query("SELECT * FROM user_connections WHERE userId = :userId AND isAccepted = 1")
    fun getUserConnections(userId: String): Flow<List<UserConnectionEntity>>

    @Query("SELECT * FROM user_connections WHERE connectedUserId = :userId AND isAccepted = 0")
    fun getPendingConnectionRequests(userId: String): Flow<List<UserConnectionEntity>>

    @Query("UPDATE user_connections SET isAccepted = 1 WHERE userId = :fromUserId AND connectedUserId = :toUserId")
    suspend fun acceptConnectionRequest(fromUserId: String, toUserId: String)

    // Shared Reminder operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSharedReminder(sharedReminder: SharedReminderEntity)

    @Update
    suspend fun updateSharedReminder(sharedReminder: SharedReminderEntity)

    @Query("DELETE FROM shared_reminders WHERE id = :sharedReminderId")
    suspend fun deleteSharedReminder(sharedReminderId: String)

    @Query("SELECT * FROM shared_reminders WHERE sharedWithUserId = :userId AND isAccepted = 1")
    fun getSharedRemindersForUser(userId: String): Flow<List<SharedReminderEntity>>

    @Query("SELECT * FROM shared_reminders WHERE ownerId = :userId")
    fun getSharedRemindersByUser(userId: String): Flow<List<SharedReminderEntity>>

    @Query("SELECT * FROM shared_reminders WHERE sharedWithUserId = :userId AND isAccepted = 0")
    fun getPendingSharedReminders(userId: String): Flow<List<SharedReminderEntity>>

    @Query("UPDATE shared_reminders SET isAccepted = 1 WHERE id = :sharedReminderId")
    suspend fun acceptSharedReminder(sharedReminderId: String)

    // Complex queries for user with connections
    @Query("""
        SELECT u.* 
        FROM users u
        LEFT JOIN user_connections uc ON u.id = uc.connectedUserId AND uc.userId = :currentUserId
        WHERE u.isCurrentUser = 0
        ORDER BY u.name ASC
    """)
    fun getUsersWithConnections(currentUserId: String): Flow<List<UserEntity>>

    @Query("""
        SELECT u.* FROM users u
        INNER JOIN user_connections uc ON u.id = uc.connectedUserId
        WHERE uc.userId = :currentUserId 
        AND uc.isAccepted = 1 
        AND uc.canSeeLocation = 1
        AND u.lastKnownLatitude IS NOT NULL 
        AND u.lastKnownLongitude IS NOT NULL
        ORDER BY u.lastLocationUpdate DESC
    """)
    fun getUsersWithVisibleLocations(currentUserId: String): Flow<List<UserEntity>>

    @Query("""
        SELECT r.* FROM reminders r
        INNER JOIN shared_reminders sr ON r.id = sr.originalReminderId
        INNER JOIN user_connections uc ON sr.ownerId = uc.connectedUserId
        WHERE sr.sharedWithUserId = :userId 
        AND sr.isAccepted = 1
        AND uc.userId = :userId
        AND uc.canSeeReminders = 1
        ORDER BY r.nextTriggerAt ASC
    """)
    fun getVisibleSharedReminders(userId: String): Flow<List<ReminderEntity>>
}
