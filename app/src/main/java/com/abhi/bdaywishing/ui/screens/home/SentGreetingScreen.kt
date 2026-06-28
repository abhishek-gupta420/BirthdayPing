package com.abhi.bdaywishing.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentGreetingScreen(
    navController: NavController,
    viewModel: SentGreetingViewModel = hiltViewModel()
) {
    val greetings by viewModel.sentGreetingsToday.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Sent Greetings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (greetings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("No greetings sent today.")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(greetings) { greeting ->
                    ListItem(
                        headlineContent = { Text("${greeting.firstName} ${greeting.lastName}") },
                        supportingContent = { 
                            Column {
                                Text(greeting.mobileNumber)
                                Text(greeting.message, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
