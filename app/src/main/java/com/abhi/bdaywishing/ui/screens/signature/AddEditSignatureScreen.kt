package com.abhi.bdaywishing.ui.screens.signature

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
import com.abhi.bdaywishing.data.local.entity.Signature

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSignatureScreen(
    navController: NavController,
    signatureId: Int?,
    viewModel: SignatureViewModel = hiltViewModel()
) {
    var signatureText by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }

    val isEditMode = signatureId != null

    LaunchedEffect(signatureId) {
        if (isEditMode) {
            val signature = viewModel.getSignatureById(signatureId!!)
            signature?.let {
                signatureText = it.signatureText
                isDefault = it.isDefault
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Signature" else "Add Signature") },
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
                value = signatureText,
                onValueChange = { signatureText = it },
                label = { Text("Signature Text") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isDefault, onCheckedChange = { isDefault = it })
                Text("Set as Default")
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    viewModel.saveSignature(
                        Signature(
                            id = signatureId ?: 0,
                            signatureText = signatureText,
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
