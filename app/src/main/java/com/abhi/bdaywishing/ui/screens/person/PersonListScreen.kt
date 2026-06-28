package com.abhi.bdaywishing.ui.screens.person

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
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
fun PersonListScreen(
    navController: NavController,
    viewModel: PersonViewModel = hiltViewModel()
) {
    val persons by viewModel.allPersons.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Person Management") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.AddEditPerson.createRoute()) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Person")
            }
        }
    ) { padding ->
        if (persons.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text("No persons added yet.")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(persons) { person ->
                    ListItem(
                        headlineContent = { Text("${person.firstName} ${person.lastName}") },
                        supportingContent = { Text("${person.mobileNumber} | DOB: ${person.dob}") },
                        modifier = Modifier.clickable { navController.navigate(Screen.AddEditPerson.createRoute(person.id)) },
                        trailingContent = {
                            IconButton(onClick = { viewModel.deletePerson(person) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}
