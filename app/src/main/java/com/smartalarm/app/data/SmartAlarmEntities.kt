package com.smartalarm.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val label: String,
    val category: String = "Morning",
    val isEnabled: Boolean = true,
    val repeatRule: String = "WEEKDAYS_NO_2_4_SAT",
    val snoozeMinutes: Int = 5,
    val missedCount: Int = 0
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dueDate: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val mlAmount: Int,
    val timestampMillis: Long
)
