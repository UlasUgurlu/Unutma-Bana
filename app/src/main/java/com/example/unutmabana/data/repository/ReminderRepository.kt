package com.example.unutmabana.data.repository

import com.example.unutmabana.data.local.ReminderDao
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.ReminderType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Hatırlatıcı işlemleri için repository arayüzü
 */
interface ReminderRepository {
    suspend fun saveReminder(reminder: ReminderEntity): String
    suspend fun updateReminder(reminder: ReminderEntity)
    suspend fun deleteReminder(reminderId: String)
    fun getReminderById(reminderId: String): Flow<ReminderEntity?>
    fun getAllReminders(): Flow<List<ReminderEntity>>
    fun getActiveReminders(): Flow<List<ReminderEntity>>
    fun getUpcomingReminders(): Flow<List<ReminderEntity>>
    fun getCompletedReminders(): Flow<List<ReminderEntity>>
    fun getRemindersByType(type: ReminderType): Flow<List<ReminderEntity>>
    suspend fun markReminderCompleted(reminderId: String, completionTime: Long = System.currentTimeMillis(), nextTrigger: Long? = null)
    suspend fun updateNextTriggerTime(reminderId: String, nextTriggerTime: Long)
    suspend fun updateReminderActiveStatus(reminderId: String, isActive: Boolean)
    suspend fun findRemindersByTagId(tagId: String): List<ReminderEntity>
}

/**
 * Hatırlatıcı repository uygulaması
 */
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override suspend fun saveReminder(reminder: ReminderEntity): String {
        reminderDao.insertReminder(reminder)
        return reminder.id
    }

    override suspend fun updateReminder(reminder: ReminderEntity) {
        reminderDao.updateReminder(reminder.copy(updatedAt = System.currentTimeMillis()))
    }

    override suspend fun deleteReminder(reminderId: String) {
        reminderDao.deleteReminderById(reminderId)
    }

    override fun getReminderById(reminderId: String): Flow<ReminderEntity?> {
        return reminderDao.getReminderById(reminderId)
    }

    override fun getAllReminders(): Flow<List<ReminderEntity>> {
        return reminderDao.getAllReminders()
    }

    override fun getActiveReminders(): Flow<List<ReminderEntity>> {
        return reminderDao.getActiveReminders()
    }

    override fun getUpcomingReminders(): Flow<List<ReminderEntity>> {
        return reminderDao.getUpcomingReminders(System.currentTimeMillis())
    }

    override fun getCompletedReminders(): Flow<List<ReminderEntity>> {
        return reminderDao.getCompletedReminders()
    }

    override fun getRemindersByType(type: ReminderType): Flow<List<ReminderEntity>> {
        return reminderDao.getRemindersByType(type)
    }

    override suspend fun markReminderCompleted(reminderId: String, completionTime: Long, nextTrigger: Long?) {
        reminderDao.markReminderCompleted(reminderId, completionTime, nextTrigger)
    }

    override suspend fun updateNextTriggerTime(reminderId: String, nextTriggerTime: Long) {
        reminderDao.updateNextTriggerTime(reminderId, nextTriggerTime)
    }

    override suspend fun updateReminderActiveStatus(reminderId: String, isActive: Boolean) {
        reminderDao.updateReminderActiveStatus(reminderId, isActive)
    }

    override suspend fun findRemindersByTagId(tagId: String): List<ReminderEntity> {
        return reminderDao.findRemindersByTagId(tagId)
    }
}