package com.abhi.bdaywishing.ui.screens.signature

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
fun SignatureListScreen(
    navController: NavController,
    viewModel: SignatureViewModel = hiltViewModel()
) {
    val signatures by viewModel.allSignatures.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Signatures") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(Screen.AddEditSignature.createRoute()) }) {
                Icon(Icons.Default.Add, contentDescription = "Add Signature")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(signatures) { signature ->
                ListItem(
                    headlineContent = { Text(signature.signatureText) },
                    modifier = Modifier.clickable { navController.navigate(Screen.AddEditSignature.createRoute(signature.id)) },
                    trailingContent = {
                        Row {
                            if (signature.isDefault) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Default", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { viewModel.deleteSignature(signature) }) {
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
