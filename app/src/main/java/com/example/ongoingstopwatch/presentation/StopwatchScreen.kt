package com.example.stopwatch

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp 
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect

@Composable
fun StopwatchScreen(service: StopwatchService?) {
    var running by remember { mutableStateOf(false) }
    var time by remember { mutableStateOf("00:00:00") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(text = time, fontSize = 40.sp,
            )

        Spacer(modifier = Modifier.height(20.dp))

        Row {
            Button(onClick = {
                service?.startStopwatch()
                running = true
            }) { Text("Start") }

            Spacer(modifier = Modifier.width(10.dp))

            Button(onClick = {
                service?.pauseStopwatch()
                running = false
            }) { Text("Pause") }

            Spacer(modifier = Modifier.width(10.dp))

            Button(onClick = {
                service?.stopStopwatch()
                running = false
            }) { Text("Stop") }
        }
    }

    LaunchedEffect(service) {
        while (true) {
            delay(1000)
            service?.let {
                val s = it.elapsedSeconds
                time = String.format("%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60)
            }
        }
    }
}
