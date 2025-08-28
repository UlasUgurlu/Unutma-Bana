package com.example.unutmabana.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.unutmabana.data.model.ReminderEntity
import com.example.unutmabana.data.model.UserEntity
import com.example.unutmabana.data.model.UserConnectionEntity
import com.example.unutmabana.data.model.SharedReminderEntity
import android.util.Log

/**
 * Uygulama veritabanı sınıfı
 */
@Database(
    entities = [
        ReminderEntity::class,
        UserEntity::class,
        UserConnectionEntity::class,
        SharedReminderEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class UnutmaBanaDatabase : RoomDatabase() {

    abstract fun reminderDao(): ReminderDao
    abstract fun userDao(): UserDao

    companion object {
        private const val DATABASE_NAME = "unutmabana_db"
        private const val TAG = "UnutmaBanaDatabase"

        @Volatile
        private var INSTANCE: UnutmaBanaDatabase? = null

        fun getInstance(context: Context): UnutmaBanaDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        UnutmaBanaDatabase::class.java,
                        DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            Log.d(TAG, "Veritabanı başarıyla oluşturuldu")
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            Log.d(TAG, "Veritabanı başarıyla açıldı")
                        }
                    })
                    .build()

                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    Log.e(TAG, "Veritabanı başlatma hatası", e)
                    // Yedek strateji: Eğer normal kurulum başarısız olursa, hafızada veritabanı oluştur
                    // Bu, uygulamanın çökmesini önler ve geçici bir çözüm sunar
                    val fallbackInstance = Room.inMemoryDatabaseBuilder(
                        context.applicationContext,
                        UnutmaBanaDatabase::class.java
                    ).build()
                    INSTANCE = fallbackInstance
                    fallbackInstance
                }
            }
        }
    }
}