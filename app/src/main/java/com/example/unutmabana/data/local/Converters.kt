package com.example.unutmabana.data.local

import androidx.room.TypeConverter
import com.example.unutmabana.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Room veritabanı için veri dönüştürücüler.
 * Kompleks veri tiplerini (liste, özel sınıflar vb.) Room'un saklayabileceği
 * primitive veri tiplerine (String, Int, vb.) dönüştürmek için kullanılır.
 */
class Converters {

    private val gson = Gson()

    // ScheduleData dönüştürücüleri
    @TypeConverter
    fun fromScheduleData(scheduleData: ScheduleData?): String? {
        return if (scheduleData == null) null else gson.toJson(scheduleData)
    }

    @TypeConverter
    fun toScheduleData(scheduleDataString: String?): ScheduleData? {
        if (scheduleDataString == null) return null
        val type = object : TypeToken<ScheduleData>() {}.type
        return gson.fromJson(scheduleDataString, type)
    }

    // GeofenceData dönüştürücüleri
    @TypeConverter
    fun fromGeofenceData(geofenceData: GeofenceData?): String? {
        return if (geofenceData == null) null else gson.toJson(geofenceData)
    }

    @TypeConverter
    fun toGeofenceData(geofenceDataString: String?): GeofenceData? {
        if (geofenceDataString == null) return null
        val type = object : TypeToken<GeofenceData>() {}.type
        return gson.fromJson(geofenceDataString, type)
    }

    // TagBindingData dönüştürücüleri
    @TypeConverter
    fun fromTagBindingData(tagBindingData: TagBindingData?): String? {
        return if (tagBindingData == null) null else gson.toJson(tagBindingData)
    }

    @TypeConverter
    fun toTagBindingData(tagBindingDataString: String?): TagBindingData? {
        if (tagBindingDataString == null) return null
        val type = object : TypeToken<TagBindingData>() {}.type
        return gson.fromJson(tagBindingDataString, type)
    }

    // Int listesi dönüştürücüleri (haftanın günleri için)
    @TypeConverter
    fun fromIntList(list: List<Int>?): String? {
        return if (list == null) null else gson.toJson(list)
    }

    @TypeConverter
    fun toIntList(listString: String?): List<Int>? {
        if (listString == null) return null
        val type = object : TypeToken<List<Int>>() {}.type
        return gson.fromJson(listString, type)
    }

    // Enum dönüştürücüleri
    @TypeConverter
    fun fromReminderType(type: ReminderType): String {
        return type.name
    }

    @TypeConverter
    fun toReminderType(typeName: String): ReminderType {
        return ReminderType.valueOf(typeName)
    }

    @TypeConverter
    fun fromRepeatType(type: RepeatType): String {
        return type.name
    }

    @TypeConverter
    fun toRepeatType(typeName: String): RepeatType {
        return RepeatType.valueOf(typeName)
    }

    @TypeConverter
    fun fromTagType(type: TagType): String {
        return type.name
    }

    @TypeConverter
    fun toTagType(typeName: String): TagType {
        return TagType.valueOf(typeName)
    }

    // User-related enum converters
    @TypeConverter
    fun fromConnectionStatus(status: ConnectionStatus): String {
        return status.name
    }

    @TypeConverter
    fun toConnectionStatus(statusName: String): ConnectionStatus {
        return ConnectionStatus.valueOf(statusName)
    }

    @TypeConverter
    fun fromConnectionType(type: ConnectionType): String {
        return type.name
    }

    @TypeConverter
    fun toConnectionType(typeName: String): ConnectionType {
        return ConnectionType.valueOf(typeName)
    }
}