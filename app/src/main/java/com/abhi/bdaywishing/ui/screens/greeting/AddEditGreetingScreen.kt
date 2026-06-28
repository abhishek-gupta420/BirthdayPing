package com.abhi.bdaywishing.ui.screens.greeting

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.abhi.bdaywishing.data.local.entity.GreetingMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditGreetingScreen(
    navController: NavController,
    messageId: Int?,
    viewModel: GreetingViewModel = hiltViewModel()
) {
    var title by remember { mutableStateOf("") }
    var messageBody by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }

    val isEditMode = messageId != null

    LaunchedEffect(messageId) {
        if (isEditMode) {
            val message = viewModel.getMessageById(messageId!!)
            message?.let {
                title = it.title
                messageBody = it.messageBody
                isDefault = it.isDefault
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Greeting" else "Add Greeting") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = messageBody,
                onValueChange = { messageBody = it },
                label = { Text("Message Body") },
                modifier = Modifier.fillMaxWidth().height(150.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
                Text("Set as Default")
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.saveMessage(
                        GreetingMessage(
                            id = messageId ?: 0,
                            title = title,
                            messageBody = messageBody,
                            isDefault = isDefault
                        )
                    )
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save")
            }
        }
    }
}
