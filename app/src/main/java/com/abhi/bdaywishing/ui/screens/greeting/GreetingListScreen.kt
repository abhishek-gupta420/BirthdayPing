package com.abhi.bdaywishing.ui.screens.greeting

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abhi.bdaywishing.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreetingListScreen(
    navController: NavController,
    viewModel: GreetingViewModel = hiltViewModel()
) {
    val messages by viewModel.allMessages.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Greeting Templates") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.AddEditGreeting.createRoute()) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Template")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(messages) { message ->
                ListItem(
                    headlineContent = { Text(message.title) },
                    supportingContent = { Text(message.messageBody, maxLines = 1) },
                    modifier = Modifier.clickable { navController.navigate(Screen.AddEditGreeting.createRoute(message.id)) },
                    trailingContent = {
                        Row {
                            if (message.isDefault) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Default", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { viewModel.deleteMessage(message) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
