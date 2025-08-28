package com.example.unutmabana.di

import android.content.Context
import com.example.unutmabana.data.local.ReminderDao
import com.example.unutmabana.data.local.UserDao
import com.example.unutmabana.data.local.UnutmaBanaDatabase
import com.example.unutmabana.data.repository.ReminderRepository
import com.example.unutmabana.data.repository.ReminderRepositoryImpl
import com.example.unutmabana.data.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): UnutmaBanaDatabase {
        return UnutmaBanaDatabase.getInstance(context)
    }
    
    @Provides
    @Singleton
    fun provideReminderDao(database: UnutmaBanaDatabase): ReminderDao {
        return database.reminderDao()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: UnutmaBanaDatabase): UserDao {
        return database.userDao()
    }
    
    @Provides
    @Singleton
    fun provideReminderRepository(reminderDao: ReminderDao): ReminderRepository {
        return ReminderRepositoryImpl(reminderDao)
    }

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository {
        return UserRepository(userDao)
    }
}