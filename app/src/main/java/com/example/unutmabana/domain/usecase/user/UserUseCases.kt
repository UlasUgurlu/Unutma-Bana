package com.example.unutmabana.domain.usecase.user

import com.example.unutmabana.data.model.ConnectionStatus
import com.example.unutmabana.data.model.ConnectionType
import com.example.unutmabana.data.model.UserEntity
import com.example.unutmabana.data.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Kullanıcı yönetimi use case'leri
 */
class CreateUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        phoneNumber: String? = null,
        profileImageUrl: String? = null,
        isCurrentUser: Boolean = false
    ): String {
        return userRepository.createUser(name, email, phoneNumber, profileImageUrl, isCurrentUser)
    }
}


class UpdateUserLocationUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String, latitude: Double, longitude: Double) {
        userRepository.updateUserLocation(userId, latitude, longitude)
    }
}

class UpdateConnectionStatusUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(userId: String, status: ConnectionStatus) {
        userRepository.updateConnectionStatus(userId, status)
    }
}

class SendConnectionRequestUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        fromUserId: String,
        toUserId: String,
        connectionType: ConnectionType = ConnectionType.FRIEND,
        canSeeLocation: Boolean = true,
        canSeeReminders: Boolean = true,
        message: String? = null
    ): String {
        return userRepository.sendConnectionRequest(
            fromUserId, toUserId, connectionType, canSeeLocation, canSeeReminders, message
        )
    }
}

class AcceptConnectionRequestUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(fromUserId: String, toUserId: String) {
        userRepository.acceptConnectionRequest(fromUserId, toUserId)
    }
}

class GetUsersWithVisibleLocationsUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(currentUserId: String): Flow<List<UserEntity>> {
        return userRepository.getUsersWithVisibleLocations(currentUserId)
    }
}

class ShareReminderUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        originalReminderId: String,
        ownerId: String,
        sharedWithUserId: String,
        allowEdit: Boolean = false,
        allowDismiss: Boolean = true,
        shareLocation: Boolean = false,
        message: String? = null
    ): String {
        return userRepository.shareReminder(
            originalReminderId, ownerId, sharedWithUserId, allowEdit, allowDismiss, shareLocation, message
        )
    }
}

class GetSharedRemindersUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(userId: String) = userRepository.getSharedRemindersForUser(userId)
}

class GetVisibleSharedRemindersUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(userId: String) = userRepository.getVisibleSharedReminders(userId)
}
