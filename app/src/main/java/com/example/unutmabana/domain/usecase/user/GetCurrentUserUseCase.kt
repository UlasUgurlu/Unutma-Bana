package com.example.unutmabana.domain.usecase.user

import com.example.unutmabana.data.model.UserEntity
import com.example.unutmabana.data.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetCurrentUserUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    operator fun invoke(): Flow<UserEntity?> {
        return userRepository.getCurrentUser()
    }
}
