package com.abhi.bdaywishing.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abhi.bdaywishing.R
import com.abhi.bdaywishing.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val personCount by viewModel.personCount.collectAsState()
    val todayBirthdays by viewModel.todayBirthdays.collectAsState()
    val selectedPersonIds by viewModel.selectedPersonIds.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard") },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.History.route) }) {
                        Icon(Icons.Default.History, contentDescription = "Sent History")
                    }
                }
            )
        },
        bottomBar = {
            Column {
                if (todayBirthdays.isNotEmpty()) {
                    Button(
                        onClick = { viewModel.wishNow() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        enabled = selectedPersonIds.isNotEmpty()
                    ) {
                        Text(text = "Wish Now (${selectedPersonIds.size})")
                    }
                }
                
                NavigationBar {
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(Screen.PersonList.route) },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Persons") },
                        label = { Text("Persons") }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate(Screen.Settings.route) },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Header with Logo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "BirthdayPing",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF534AB7),
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider(thickness = 1.dp, color = Color.LightGray)

            Column(modifier = Modifier.padding(16.dp)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Total Persons", style = MaterialTheme.typography.titleMedium)
                        Text(text = "$personCount", style = MaterialTheme.typography.headlineLarge)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(text = "Today's Birthdays", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))
                
                if (todayBirthdays.isEmpty()) {
                    Text(text = "No birthdays today!", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn {
                        items(todayBirthdays) { person ->
                            val isSelected = selectedPersonIds.contains(person.id)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                onClick = { viewModel.toggleSelection(person.id) }
                            ) {
                                ListItem(
                                    headlineContent = { Text("${person.firstName} ${person.lastName}") },
                                    supportingContent = { Text(person.mobileNumber) },
                                    leadingContent = { 
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { viewModel.toggleSelection(person.id) }
                                        )
                                    },
                                    trailingContent = { Icon(Icons.Default.Star, contentDescription = null) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
