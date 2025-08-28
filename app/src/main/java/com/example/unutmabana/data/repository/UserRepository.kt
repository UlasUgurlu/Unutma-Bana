package com.example.unutmabana.data.repository

import com.example.unutmabana.data.local.UserDao
import com.example.unutmabana.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kullanıcı verilerini yöneten repository
 */
@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao
) {

    // User management
    suspend fun createUser(
        name: String,
        email: String,
        phoneNumber: String? = null,
        profileImageUrl: String? = null,
        isCurrentUser: Boolean = false
    ): String {
        val userId = UUID.randomUUID().toString()
        val user = UserEntity(
            id = userId,
            name = name,
            email = email,
            phoneNumber = phoneNumber,
            profileImageUrl = profileImageUrl,
            isCurrentUser = isCurrentUser,
            connectionStatus = if (isCurrentUser) ConnectionStatus.ONLINE else ConnectionStatus.OFFLINE,
            createdAt = System.currentTimeMillis()
        )
        userDao.insertUser(user)
        return userId
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun deleteUser(user: UserEntity) {
        userDao.deleteUser(user)
    }

    fun getUserById(userId: String): Flow<UserEntity?> {
        return userDao.getUserById(userId)
    }

    fun getCurrentUser(): Flow<UserEntity?> {
        return userDao.getCurrentUser()
    }

    fun getAllOtherUsers(): Flow<List<UserEntity>> {
        return userDao.getAllOtherUsers()
    }

    suspend fun setCurrentUser(userId: String) {
        userDao.clearCurrentUser()
        userDao.setCurrentUser(userId)
    }

    suspend fun updateUserLocation(userId: String, latitude: Double, longitude: Double) {
        userDao.updateUserLocation(userId, latitude, longitude, System.currentTimeMillis())
    }

    suspend fun updateConnectionStatus(userId: String, status: ConnectionStatus) {
        userDao.updateConnectionStatus(userId, status)
    }

    // Connection management
    suspend fun sendConnectionRequest(
        fromUserId: String,
        toUserId: String,
        connectionType: ConnectionType = ConnectionType.FRIEND,
        canSeeLocation: Boolean = true,
        canSeeReminders: Boolean = true,
        message: String? = null
    ): String {
        val connection = UserConnectionEntity(
            userId = fromUserId,
            connectedUserId = toUserId,
            connectionType = connectionType,
            canSeeLocation = canSeeLocation,
            canSeeReminders = canSeeReminders,
            isAccepted = false
        )
        userDao.insertConnection(connection)
        return "${fromUserId}_${toUserId}"
    }

    suspend fun acceptConnectionRequest(fromUserId: String, toUserId: String) {
        userDao.acceptConnectionRequest(fromUserId, toUserId)
        
        // Create reciprocal connection
        val reciprocalConnection = UserConnectionEntity(
            userId = toUserId,
            connectedUserId = fromUserId,
            connectionType = ConnectionType.FRIEND,
            canSeeLocation = true,
            canSeeReminders = true,
            isAccepted = true
        )
        userDao.insertConnection(reciprocalConnection)
    }

    suspend fun updateConnection(connection: UserConnectionEntity) {
        userDao.updateConnection(connection)
    }

    suspend fun removeConnection(userId: String, connectedUserId: String) {
        userDao.deleteConnection(userId, connectedUserId)
        userDao.deleteConnection(connectedUserId, userId) // Remove reciprocal connection
    }

    fun getUserConnections(userId: String): Flow<List<UserConnectionEntity>> {
        return userDao.getUserConnections(userId)
    }

    fun getPendingConnectionRequests(userId: String): Flow<List<UserConnectionEntity>> {
        return userDao.getPendingConnectionRequests(userId)
    }

    fun getUsersWithConnections(currentUserId: String): Flow<List<UserEntity>> {
        return userDao.getUsersWithConnections(currentUserId)
    }

    fun getUsersWithVisibleLocations(currentUserId: String): Flow<List<UserEntity>> {
        return userDao.getUsersWithVisibleLocations(currentUserId)
    }

    // Shared reminders management
    suspend fun shareReminder(
        originalReminderId: String,
        ownerId: String,
        sharedWithUserId: String,
        allowEdit: Boolean = false,
        allowDismiss: Boolean = true,
        shareLocation: Boolean = false,
        message: String? = null
    ): String {
        val sharedReminderId = UUID.randomUUID().toString()
        val sharedReminder = SharedReminderEntity(
            id = sharedReminderId,
            originalReminderId = originalReminderId,
            ownerId = ownerId,
            sharedWithUserId = sharedWithUserId,
            shareType = if (allowEdit) ShareType.COLLABORATE else ShareType.VIEW_ONLY,
            isAccepted = false,
            canEdit = allowEdit,
            canComplete = allowDismiss
        )
        userDao.insertSharedReminder(sharedReminder)
        return sharedReminderId
    }

    suspend fun acceptSharedReminder(sharedReminderId: String) {
        userDao.acceptSharedReminder(sharedReminderId)
    }

    suspend fun updateSharedReminder(sharedReminder: SharedReminderEntity) {
        userDao.updateSharedReminder(sharedReminder)
    }

    suspend fun removeSharedReminder(sharedReminderId: String) {
        userDao.deleteSharedReminder(sharedReminderId)
    }

    fun getSharedRemindersForUser(userId: String): Flow<List<SharedReminderEntity>> {
        return userDao.getSharedRemindersForUser(userId)
    }

    fun getSharedRemindersByUser(userId: String): Flow<List<SharedReminderEntity>> {
        return userDao.getSharedRemindersByUser(userId)
    }

    fun getPendingSharedReminders(userId: String): Flow<List<SharedReminderEntity>> {
        return userDao.getPendingSharedReminders(userId)
    }

    fun getVisibleSharedReminders(userId: String): Flow<List<ReminderEntity>> {
        return userDao.getVisibleSharedReminders(userId)
    }

    // Utility functions
    suspend fun getCurrentUserId(): String? {
        return getCurrentUser().first()?.id
    }

    suspend fun isUserConnectedTo(userId: String, targetUserId: String): Boolean {
        val connections = getUserConnections(userId).first()
        return connections.any { it.connectedUserId == targetUserId && it.isAccepted }
    }

    suspend fun canUserSeeLocation(viewerId: String, targetUserId: String): Boolean {
        val connections = getUserConnections(viewerId).first()
        return connections.any { 
            it.connectedUserId == targetUserId && 
            it.isAccepted && 
            it.canSeeLocation 
        }
    }

    suspend fun canUserSeeReminders(viewerId: String, targetUserId: String): Boolean {
        val connections = getUserConnections(viewerId).first()
        return connections.any { 
            it.connectedUserId == targetUserId && 
            it.isAccepted && 
            it.canSeeReminders 
        }
    }
}
