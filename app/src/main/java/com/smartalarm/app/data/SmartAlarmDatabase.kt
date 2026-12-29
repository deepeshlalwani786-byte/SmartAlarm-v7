package com.smartalarm.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AlarmEntity::class, TaskEntity::class, WaterLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SmartAlarmDatabase : RoomDatabase() {
    abstract fun dao(): SmartAlarmDao

    companion object {
        @Volatile
        private var INSTANCE: SmartAlarmDatabase? = null

        fun getInstance(context: Context): SmartAlarmDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartAlarmDatabase::class.java,
                    "smartalarm_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
