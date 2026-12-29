package com.smartalarm.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartalarm.app.ui.theme.AccentTheme
import com.smartalarm.app.ui.theme.SmartAlarmTheme
import com.smartalarm.app.viewmodel.SmartAlarmViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: SmartAlarmViewModel = viewModel()
            val accent by vm.accent.collectAsState()
            SmartAlarmTheme(accent = accent) {
                SmartAlarmApp(vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartAlarmApp(vm: SmartAlarmViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showThemePicker by remember { mutableStateOf(false) }

    val alarms by vm.alarms.collectAsState()
    val waterMl by vm.waterTodayMl.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val accent by vm.accent.collectAsState()

    val tabs = listOf(
        Triple("Alarms", Icons.Default.Alarm, 0),
        Triple("Water", Icons.Default.WaterDrop, 1),
        Triple("Timer", Icons.Default.Timer, 2),
        Triple("Tasks", Icons.Default.CheckCircle, 3)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmartAlarm v7") },
                actions = {
                    IconButton(onClick = { showThemePicker = !showThemePicker }) {
                        Icon(Icons.Default.Palette, contentDescription = "Theme")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEach { (title, icon, idx) ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = { Icon(icon, contentDescription = title) },
                        label = { Text(title) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        val nextHour = (5 + alarms.size) % 24
                        vm.addQuickAlarm(nextHour, 30, "Turf & Pranayama")
                    }
                ) {
                    Icon(Icons.Default.Alarm, contentDescription = "Add Alarm")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (showThemePicker) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AccentTheme.entries.take(3).forEach { theme ->
                        FilterChip(
                            selected = accent == theme,
                            onClick = { vm.setAccent(theme) },
                            label = { Text(theme.label.substringBefore(" ")) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(alarms, key = { it.id }) { alarm ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "%02d:%02d".format(alarm.hour, alarm.minute),
                                            style = MaterialTheme.typography.headlineMedium
                                        )
                                        Text(alarm.label, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Switch(
                                        checked = alarm.isEnabled,
                                        onCheckedChange = { vm.toggleAlarm(alarm) }
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val goalMl = 3000
                    Text("Hydration Today: $waterMl / $goalMl ml", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { (waterMl.toFloat() / goalMl).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { vm.logWater(250) }) { Text("+250 ml") }
                        Button(onClick = { vm.logWater(500) }) { Text("+500 ml") }
                    }
                }
                2 -> {
                    var seconds by remember { mutableIntStateOf(300) }
                    var running by remember { mutableStateOf(false) }
                    LaunchedEffect(running, seconds) {
                        if (running && seconds > 0) {
                            delay(1000L)
                            seconds -= 1
                        } else if (seconds == 0) {
                            running = false
                        }
                    }
                    Text(
                        text = "%02d:%02d".format(seconds / 60, seconds % 60),
                        style = MaterialTheme.typography.displayLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { running = !running }) {
                            Text(if (running) "Pause" else "Start")
                        }
                        Button(onClick = { running = false; seconds = 300 }) { Text("Reset") }
                    }
                }
                3 -> {
                    var title by remember { mutableStateOf("") }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.weight(1f),
                            label = { Text("New task") }
                        )
                        Button(onClick = { vm.addTask(title); title = "" }) { Text("Add") }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tasks, key = { it.id }) { task ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { vm.toggleTask(task) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null
                                    )
                                    Text(task.title)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
