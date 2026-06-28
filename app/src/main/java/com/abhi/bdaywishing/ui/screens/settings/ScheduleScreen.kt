package com.abhi.bdaywishing.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    navController: NavController,
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val savedHour by viewModel.scheduleHour.collectAsState()
    val savedMinute by viewModel.scheduleMinute.collectAsState()

    var hourInput by remember { mutableStateOf("") }
    var minuteInput by remember { mutableStateOf("") }
    var amPm by remember { mutableStateOf("AM") }

    LaunchedEffect(savedHour, savedMinute) {
        val displayHour = if (savedHour == 0) 12 else if (savedHour > 12) savedHour - 12 else savedHour
        amPm = if (savedHour >= 12) "PM" else "AM"
        hourInput = displayHour.toString()
        minuteInput = String.format("%02d", savedMinute)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Automatic Scheduler") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text(
                text = "Configure Daily Wish Time",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "The app will automatically check for birthdays and send messages at this time every day.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = hourInput,
                    onValueChange = { if (it.length <= 2) hourInput = it },
                    label = { Text("Hour") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                
                Text(":", style = MaterialTheme.typography.headlineMedium)
                
                OutlinedTextField(
                    value = minuteInput,
                    onValueChange = { if (it.length <= 2) minuteInput = it },
                    label = { Text("Minute") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                var amPmExpanded by remember { mutableStateOf(false) }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { amPmExpanded = true },
                        modifier = Modifier.fillMaxWidth().height(56.dp)
                    ) {
                        Text(amPm)
                    }
                    DropdownMenu(
                        expanded = amPmExpanded,
                        onDismissRequest = { amPmExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("AM") },
                            onClick = { amPm = "AM"; amPmExpanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("PM") },
                            onClick = { amPm = "PM"; amPmExpanded = false }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    val h = hourInput.toIntOrNull() ?: 0
                    val m = minuteInput.toIntOrNull() ?: 0
                    
                    if (h in 1..12 && m in 0..59) {
                        var finalHour = if (amPm == "PM") {
                            if (h == 12) 12 else h + 12
                        } else {
                            if (h == 12) 0 else h
                        }
                        viewModel.updateSchedule(finalHour, m)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Schedule")
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Current Schedule",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Every day at ${String.format("%02d:%02d %s", 
                            if (savedHour == 0) 12 else if (savedHour > 12) savedHour - 12 else savedHour,
                            savedMinute,
                            if (savedHour >= 12) "PM" else "AM")}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }
    }
}
