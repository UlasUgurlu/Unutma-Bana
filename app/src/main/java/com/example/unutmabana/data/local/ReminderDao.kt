package com.example.unutmabana.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.ReminderType
import kotlinx.coroutines.flow.Flow

/**
 * Hatırlatıcı veritabanı işlemleri için DAO (Data Access Object)
 */
@Dao
interface ReminderDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :reminderId")
    suspend fun deleteReminderById(reminderId: String)

    @Query("SELECT * FROM reminders WHERE id = :reminderId")
    fun getReminderById(reminderId: String): Flow<ReminderEntity?>

    @Query("SELECT * FROM reminders ORDER BY nextTriggerAt ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isActive = 1 AND isCompleted = 0 ORDER BY nextTriggerAt ASC")
    fun getActiveReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isActive = 1 AND isCompleted = 0 AND nextTriggerAt <= :currentTime ORDER BY nextTriggerAt ASC")
    fun getUpcomingReminders(currentTime: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE isCompleted = 1 ORDER BY lastCompletedAt DESC")
    fun getCompletedReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE type = :type ORDER BY nextTriggerAt ASC")
    fun getRemindersByType(type: ReminderType): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE type = :type AND isActive = 1 AND isCompleted = 0 ORDER BY nextTriggerAt ASC")
    fun getActiveRemindersByType(type: ReminderType): Flow<List<ReminderEntity>>

    @Query("UPDATE reminders SET lastCompletedAt = :completionTime, isCompleted = 1, nextTriggerAt = :nextTrigger WHERE id = :reminderId")
    suspend fun markReminderCompleted(reminderId: String, completionTime: Long, nextTrigger: Long?)

    @Query("UPDATE reminders SET nextTriggerAt = :nextTriggerTime WHERE id = :reminderId")
    suspend fun updateNextTriggerTime(reminderId: String, nextTriggerTime: Long)

    @Query("UPDATE reminders SET isActive = :isActive WHERE id = :reminderId")
    suspend fun updateReminderActiveStatus(reminderId: String, isActive: Boolean)

    @Query("SELECT * FROM reminders WHERE (type = 'QR' OR type = 'NFC') AND tagBinding LIKE '%' || :tagId || '%'")
    suspend fun findRemindersByTagId(tagId: String): List<ReminderEntity>
}