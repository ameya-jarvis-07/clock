package com.example.clock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.clock.ui.theme.ClockTheme
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClockTheme {
                ClockApp()
            }
        }
    }
}

@Composable
fun ClockApp() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.CLOCK) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            val modifier = Modifier.padding(innerPadding)

            when (currentDestination) {
                AppDestinations.ALARM -> AlarmPage(modifier)
                AppDestinations.CLOCK -> ClockPage(modifier)
                AppDestinations.TIMER -> TimerPage(modifier)
                AppDestinations.STOPWATCH -> StopwatchPage(modifier)
            }
        }
    }
}

@Composable
fun ClockPage(modifier: Modifier = Modifier) {
    var time by remember { mutableStateOf(Calendar.getInstance().time) }
    
    LaunchedEffect(Unit) {
        while (true) {
            time = Calendar.getInstance().time
            kotlinx.coroutines.delay(1000)
        }
    }

    val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val dateFormatter = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = timeFormatter.format(time),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dateFormatter.format(time),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun AlarmPage(modifier: Modifier = Modifier) {
    val alarms = remember {
        mutableStateListOf(
            AlarmItem("07:00", "Weekday", true),
            AlarmItem("08:30", "Weekend", false),
            AlarmItem("09:00", "Gym", true)
        )
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Alarms",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(alarms) { alarm ->
                AlarmRow(alarm)
            }
        }
    }
}

@Composable
fun AlarmRow(alarm: AlarmItem) {
    var isEnabled by remember { mutableStateOf(alarm.isEnabled) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isEnabled) MaterialTheme.colorScheme.surfaceVariant 
                            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = alarm.time, style = MaterialTheme.typography.displaySmall)
                Text(text = alarm.label, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(checked = isEnabled, onCheckedChange = { isEnabled = it })
        }
    }
}

data class AlarmItem(val time: String, val label: String, val isEnabled: Boolean)

@Composable
fun StopwatchPage(modifier: Modifier = Modifier) {
    var timeMillis by remember { mutableStateOf(0L) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            val startTime = System.currentTimeMillis() - timeMillis
            while (isRunning) {
                timeMillis = System.currentTimeMillis() - startTime
                kotlinx.coroutines.delay(10)
            }
        }
    }

    val minutes = (timeMillis / 60000) % 60
    val seconds = (timeMillis / 1000) % 60
    val centis = (timeMillis / 10) % 100

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format(Locale.getDefault(), "%02d:%02d.%02d", minutes, seconds, centis),
            style = MaterialTheme.typography.displayLarge,
            fontSize = 64.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { isRunning = !isRunning }) {
                Text(if (isRunning) "Stop" else "Start")
            }
            OutlinedButton(onClick = {
                isRunning = false
                timeMillis = 0
            }) {
                Text("Reset")
            }
        }
    }
}

@Composable
fun TimerPage(modifier: Modifier = Modifier) {
    var timeLeftMillis by remember { mutableStateOf(60000L) } // Default 1 min
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            while (isRunning && timeLeftMillis > 0) {
                kotlinx.coroutines.delay(100)
                timeLeftMillis = (timeLeftMillis - 100).coerceAtLeast(0)
                if (timeLeftMillis == 0L) isRunning = false
            }
        }
    }

    val minutes = (timeLeftMillis / 60000) % 60
    val seconds = (timeLeftMillis / 1000) % 60

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
            style = MaterialTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { isRunning = !isRunning }) {
                Text(if (isRunning) "Stop" else "Start")
            }
            OutlinedButton(onClick = {
                isRunning = false
                timeLeftMillis = 60000L
            }) {
                Text("Reset")
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    ALARM("Alarm", Icons.Default.Alarm),
    CLOCK("Clock", Icons.Default.Schedule),
    TIMER("Timer", Icons.Default.HourglassEmpty),
    STOPWATCH("Stopwatch", Icons.Default.Timer),
}
