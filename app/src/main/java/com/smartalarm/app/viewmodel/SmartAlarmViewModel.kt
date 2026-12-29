package com.smartalarm.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.smartalarm.app.data.AlarmEntity
import com.smartalarm.app.data.SmartAlarmDatabase
import com.smartalarm.app.data.TaskEntity
import com.smartalarm.app.data.WaterLogEntity
import com.smartalarm.app.ui.theme.AccentTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class SmartAlarmViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = SmartAlarmDatabase.getInstance(app).dao()
    private val todayKey: String = LocalDate.now().toString()

    val alarms: StateFlow<List<AlarmEntity>> = dao.observeAlarms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<TaskEntity>> = dao.observeTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterTodayMl: StateFlow<Int> = dao.observeWaterForDate(todayKey)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _accent = MutableStateFlow(AccentTheme.HYPER_CYAN)
    val accent: StateFlow<AccentTheme> = _accent.asStateFlow()

    fun setAccent(theme: AccentTheme) {
        _accent.value = theme
    }

    fun addQuickAlarm(hour: Int, minute: Int, label: String) {
        viewModelScope.launch {
            dao.insertAlarm(AlarmEntity(hour = hour, minute = minute, label = label))
        }
    }

    fun toggleAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            dao.updateAlarm(alarm.copy(isEnabled = !alarm.isEnabled))
        }
    }

    fun logWater(ml: Int) {
        viewModelScope.launch {
            dao.insertWaterLog(
                WaterLogEntity(
                    dateKey = todayKey,
                    mlAmount = ml,
                    timestampMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            dao.insertTask(TaskEntity(title = title.trim(), dueDate = todayKey))
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            dao.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }
}
